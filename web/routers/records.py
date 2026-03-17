import traceback
import copy
import os
import uuid
import mimetypes
from fastapi import APIRouter, Depends, HTTPException, UploadFile, File, Form
from pydantic import BaseModel
from typing import Any, Dict, Optional
from sqlalchemy.orm import Session
from src.database.connection import get_db
from src.services import auth_service, record_service, search_service
from src.database.models import User, MedicalRecord, MedicalRecordPhoto
from web.schemas import RecordData, SimilarSearchInput

router = APIRouter(
    prefix="/api/records",
    tags=["records"],
    dependencies=[Depends(auth_service.get_current_active_user)]
)

UPLOAD_ROOT = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
    "uploads",
    "record_photos"
)
os.makedirs(UPLOAD_ROOT, exist_ok=True)

@router.get("/{record_id}")
async def get_record(
    record_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(auth_service.get_current_active_user)
):
    """
    Get a specific medical record
    """
    record = db.query(MedicalRecord).filter(MedicalRecord.id == record_id).first()
    if not record:
        raise HTTPException(status_code=404, detail="Record not found")

    if not auth_service.check_record_permission(db, current_user, record, required="read"):
        raise HTTPException(status_code=403, detail="无权访问该记录")

    record_data = record_service.get_record_by_id(db, record_id)

    # Attach permission info for frontend
    can_edit = auth_service.check_record_permission(db, current_user, record, required="write")
    owner_name = None
    if record.user:
        owner_name = record.user.real_name or record.user.username
    record_data["permissions"] = {
        "can_edit": can_edit,
        "can_delete": can_edit,
        "is_owner": record.user_id == current_user.id,
        "owner_name": owner_name
    }

    return record_data

@router.delete("/{record_id}")
async def delete_record(
    record_id: int, 
    db: Session = Depends(get_db),
    current_user: User = Depends(auth_service.get_current_active_user)
):
    """
    Delete a specific medical record
    """
    record = db.query(MedicalRecord).filter(MedicalRecord.id == record_id).first()
    if not record:
        raise HTTPException(status_code=404, detail="Record not found")

    # Permission check: need write permission to delete
    if not auth_service.check_record_permission(db, current_user, record, required="write"):
        raise HTTPException(status_code=403, detail="无权删除该记录")
        
    db.delete(record)
    db.commit()
    
    return {"status": "success", "message": f"Record {record_id} deleted"}

@router.post("/save")
async def save_record(
    data: RecordData, 
    db: Session = Depends(get_db),
    current_user: User = Depends(auth_service.get_current_active_user)
):
    """
    Save medical record using Relational Skeleton + JSONB Flesh pattern.
    Only update when an explicit record_id is provided; otherwise always create a new record.
    """
    try:
        if data.record_id is not None:
            existing = db.query(MedicalRecord).filter(MedicalRecord.id == data.record_id).first()
            if not existing:
                raise HTTPException(status_code=404, detail="记录不存在")
            if not auth_service.check_record_permission(db, current_user, existing, required="write"):
                raise HTTPException(status_code=403, detail="无权修改该记录")

        return record_service.save_medical_record(db, data.dict(), user_id=current_user.id)
    except HTTPException:
        raise
    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        db.rollback()
        traceback.print_exc()
        raise HTTPException(status_code=500, detail=str(e))


@router.post("/photos/upload")
async def upload_record_photo(
    file: UploadFile = File(...),
    source: str = Form("personal_photo"),
    db: Session = Depends(get_db),
    current_user: User = Depends(auth_service.get_current_active_user)
):
    """
    Upload a personal medical-record photo and persist its metadata for later binding.
    """
    content = await file.read()
    if not content:
        raise HTTPException(status_code=400, detail="上传图片为空")

    mime_type = file.content_type or mimetypes.guess_type(file.filename or "")[0] or "application/octet-stream"
    ext = os.path.splitext(file.filename or "")[1] or mimetypes.guess_extension(mime_type) or ".jpg"
    stored_filename = f"{uuid.uuid4().hex}{ext}"
    abs_path = os.path.join(UPLOAD_ROOT, stored_filename)

    with open(abs_path, "wb") as out:
        out.write(content)

    file_url = f"/uploads/record_photos/{stored_filename}"
    photo = MedicalRecordPhoto(
        uploader_id=current_user.id,
        source=source or "personal_photo",
        original_filename=file.filename or stored_filename,
        stored_filename=stored_filename,
        file_path=abs_path,
        file_url=file_url,
        mime_type=mime_type,
        size_bytes=len(content),
        extra_data={}
    )
    db.add(photo)
    db.commit()
    db.refresh(photo)

    return {
        "status": "success",
        "message": "病案照片上传成功",
        "photo": {
            "id": photo.id,
            "record_id": photo.record_id,
            "patient_id": photo.patient_id,
            "source": photo.source,
            "original_filename": photo.original_filename,
            "stored_filename": photo.stored_filename,
            "file_url": photo.file_url,
            "mime_type": photo.mime_type,
            "size_bytes": photo.size_bytes,
            "created_at": photo.created_at.isoformat()
        }
    }


@router.get("/{record_id}/photos")
async def get_record_photos(
    record_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(auth_service.get_current_active_user)
):
    record = db.query(MedicalRecord).filter(MedicalRecord.id == record_id).first()
    if not record:
        raise HTTPException(status_code=404, detail="Record not found")

    if not auth_service.check_record_permission(db, current_user, record, required="read"):
        raise HTTPException(status_code=403, detail="无权访问该记录图片")

    photos = db.query(MedicalRecordPhoto).filter(MedicalRecordPhoto.record_id == record_id).order_by(MedicalRecordPhoto.created_at.desc()).all()
    return [
        {
            "id": photo.id,
            "record_id": photo.record_id,
            "patient_id": photo.patient_id,
            "source": photo.source,
            "original_filename": photo.original_filename,
            "stored_filename": photo.stored_filename,
            "file_url": photo.file_url,
            "mime_type": photo.mime_type,
            "size_bytes": photo.size_bytes,
            "created_at": photo.created_at.isoformat()
        }
        for photo in photos
    ]

@router.post("/search_similar")
async def search_similar_records(
    data: SimilarSearchInput,
    db: Session = Depends(get_db)
):
    """
    Search for similar medical records based on pulse grid data.
    Uses LLM for semantic vector extraction when available, falls back to keyword matching.
    """
    from src.services.llm_service import llm_service
    current_grid = data.pulse_grid
    return search_service.search_similar_records(db, current_grid, llm_service=llm_service)


@router.post("/precompute-vectors")
async def precompute_vectors(
    db: Session = Depends(get_db),
    current_user: User = Depends(auth_service.check_admin)
):
    """
    Batch precompute LLM pulse vectors for all records that don't have one cached.
    Admin only.
    """
    from src.services.llm_service import llm_service
    updated = search_service.precompute_pulse_vectors(db, llm_service)
    return {"status": "success", "updated": updated}


class AnalysisUpdate(BaseModel):
    ai_analysis: Optional[Dict[str, Any]] = None


@router.patch("/{record_id}/analysis")
async def update_record_analysis(
    record_id: int,
    data: AnalysisUpdate,
    db: Session = Depends(get_db),
    current_user: User = Depends(auth_service.get_current_active_user)
):
    """Save AI analysis result to an existing record."""
    record = db.query(MedicalRecord).filter(MedicalRecord.id == record_id).first()
    if not record:
        raise HTTPException(status_code=404, detail="Record not found")

    if not auth_service.check_record_permission(db, current_user, record, required="write"):
        raise HTTPException(status_code=403, detail="无权修改该记录")

    new_data = copy.deepcopy(record.data) if record.data else {}
    new_data["ai_analysis"] = data.ai_analysis
    record.data = new_data
    db.commit()

    return {"status": "success", "message": "AI分析结果已保存"}
