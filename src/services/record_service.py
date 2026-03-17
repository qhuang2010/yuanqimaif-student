from typing import Dict, Any, List
from sqlalchemy.orm import Session
from sqlalchemy import func, or_
from datetime import datetime, date
from src.database.models import Patient, MedicalRecord, Practitioner, MedicalRecordPhoto
from pypinyin import lazy_pinyin, Style
import re

def _parse_age(raw) -> int:
    """Extract numeric age from strings like '49岁', '49', 49."""
    if raw is None:
        return None
    s = str(raw).strip()
    m = re.search(r'\d+', s)
    return int(m.group()) if m else None

def save_medical_record(db: Session, data: Dict[str, Any], user_id: int = None) -> Dict[str, Any]:
    """
    Business logic for saving or updating a medical record.
    Uses Relational Skeleton + JSONB Flesh pattern.
    """
    patient_info = data.get("patient_info", {})
    medical_info = data.get("medical_record", {})
    mode = data.get("mode", "personal")
    patient_id = data.get("patient_id")
    attachments = data.get("attachments") or {}

    # 1. Handle Patient
    patient = None
    if mode == "shadowing":
        if not patient_id:
            raise ValueError("跟诊模式必须先选择已有患者主档")
        patient = db.query(Patient).filter(Patient.id == patient_id).first()
        if not patient:
            raise ValueError("所选患者主档不存在")
    else:
        patient_name = patient_info.get("name")
        if not patient_name:
            raise ValueError("Patient name is required")

        patient_query = db.query(Patient).filter(Patient.name == patient_name)

        if patient_info.get("phone"):
            patient_query = patient_query.filter(Patient.phone == patient_info.get("phone"))
        else:
            # Build filter dynamically to avoid filter(None) undefined behavior
            if patient_info.get("gender"):
                patient_query = patient_query.filter(Patient.gender == patient_info.get("gender"))
            parsed_age = _parse_age(patient_info.get("age"))
            if parsed_age is not None:
                patient_query = patient_query.filter(Patient.age == parsed_age)

        patient = patient_query.first()

        if not patient:
            pinyin_initials = "".join(lazy_pinyin(patient_name, style=Style.FIRST_LETTER))

            creator_id = user_id if user_id else None

            patient = Patient(
                name=patient_name,
                gender=patient_info.get("gender"),
                age=_parse_age(patient_info.get("age")),
                phone=patient_info.get("phone"),
                pinyin=pinyin_initials,
                info=patient_info,
                creator_id=creator_id
            )
            db.add(patient)
            db.flush()  # Get ID without committing
        else:
            if patient_info.get("phone") and not patient.phone:
                patient.phone = patient_info.get("phone")
            if not patient.pinyin:
                patient.pinyin = "".join(lazy_pinyin(patient.name, style=Style.FIRST_LETTER))
    
    # 2. Create or Update Medical Record
    record_id = data.get("record_id")
    existing_record = None
    if record_id is not None:
        existing_record = db.query(MedicalRecord).filter(MedicalRecord.id == record_id).first()
        if not existing_record:
            raise ValueError("Record not found")
        if existing_record.patient_id != patient.id:
            raise ValueError("Record does not belong to the selected patient")
    
    complaint = medical_info.get("complaint")
    diagnosis = medical_info.get("diagnosis", "")
    teacher_name = data.get("teacher", "")
    practitioner_id = None
    
    if mode == "personal":
        doc = db.query(Practitioner).filter(Practitioner.role == "doctor").first()
        if doc:
            practitioner_id = doc.id
    elif mode == "shadowing":
         if teacher_name:
             teacher = db.query(Practitioner).filter(Practitioner.name == teacher_name, Practitioner.role == "teacher").first()
             if teacher:
                 practitioner_id = teacher.id
    
    record_data = {
        "medical_record": medical_info,
        "pulse_grid": data.get("pulse_grid", {}),
        "raw_input": data,
        "client_info": {
            "mode": mode,
            "teacher": teacher_name,
            "practitioner_id": practitioner_id,
            "user_id": user_id
        }
    }

    # Preserve AI analysis if provided
    ai_analysis = data.get("ai_analysis")
    if ai_analysis:
        record_data["ai_analysis"] = ai_analysis

    photo_payloads = attachments.get("photos") or medical_info.get("photos") or []
    normalized_photos = []
    for photo in photo_payloads:
        if not isinstance(photo, dict):
            continue
        photo_id = photo.get("id")
        db_photo = None
        if photo_id is not None:
            db_photo = db.query(MedicalRecordPhoto).filter(MedicalRecordPhoto.id == photo_id).first()
        if db_photo:
            normalized_photos.append(
                {
                    "id": db_photo.id,
                    "file_url": db_photo.file_url,
                    "source": db_photo.source,
                    "original_filename": db_photo.original_filename,
                    "mime_type": db_photo.mime_type,
                    "size_bytes": db_photo.size_bytes,
                    "uploaded_at": db_photo.created_at.isoformat()
                }
            )
        else:
            normalized_photos.append(photo)

    if normalized_photos:
        record_data["attachments"] = {"photos": normalized_photos}
        record_data["medical_record"] = {
            **medical_info,
            "photos": normalized_photos
        }
    
    if existing_record:
        existing_record.complaint = complaint
        existing_record.diagnosis = diagnosis
        existing_record.data = record_data
        existing_record.practitioner_id = practitioner_id
        existing_record.user_id = user_id # Track who updated it
        existing_record.updated_at = datetime.now()
        record_id = existing_record.id
        message = "Record updated successfully"
    else:
        new_record = MedicalRecord(
            patient_id=patient.id,
            complaint=complaint,
            diagnosis=diagnosis,
            data=record_data,
            practitioner_id=practitioner_id,
            user_id=user_id
        )
        db.add(new_record)
        db.flush() # To get the ID before commit if needed
        record_id = new_record.id
        message = "Record saved successfully"

    if photo_payloads:
        photo_ids = [photo.get("id") for photo in photo_payloads if isinstance(photo, dict) and photo.get("id") is not None]
        if photo_ids:
            db.query(MedicalRecordPhoto).filter(MedicalRecordPhoto.id.in_(photo_ids)).update(
                {
                    MedicalRecordPhoto.record_id: record_id,
                    MedicalRecordPhoto.patient_id: patient.id,
                    MedicalRecordPhoto.updated_at: datetime.now()
                },
                synchronize_session=False
            )

    db.commit()
    return {
        "status": "success", 
        "message": message, 
        "record_id": record_id,
        "patient_id": patient.id,
        "practitioner_id": practitioner_id
    }

def get_patient_history(db: Session, patient_id: int) -> List[Dict[str, Any]]:
    records = db.query(MedicalRecord)\
        .filter(MedicalRecord.patient_id == patient_id)\
        .order_by(MedicalRecord.visit_date.desc())\
        .all()
    return [
        {
            "id": r.id,
            "visit_date": r.visit_date.strftime("%Y-%m-%d"),
            "complaint": r.complaint
        }
        for r in records
    ]

def get_record_by_id(db: Session, record_id: int) -> Dict[str, Any]:
    record = db.query(MedicalRecord).filter(MedicalRecord.id == record_id).first()
    if not record:
        return None

    # Build patient_info from the related Patient
    patient = record.patient
    patient_info = {}
    if patient:
        patient_info = {
            "id": patient.id,
            "name": patient.name,
            "age": patient.age,
            "gender": patient.gender,
            "phone": patient.phone
        }

    response_data = {
        "record_id": record.id,
        "user_id": record.user_id,
        "patient_id": record.patient_id,
        "patient_info": patient_info,
        "medical_record": {},
        "pulse_grid": {},
        "raw_input": None,
        "ai_analysis": None
    }

    if record.data:
        record_data = record.data
        if "medical_record" in record_data:
            response_data["medical_record"] = record_data["medical_record"]
        if "pulse_grid" in record_data:
            response_data["pulse_grid"] = record_data["pulse_grid"]
        if "raw_input" in record_data:
            response_data["raw_input"] = record_data["raw_input"]
        if "ai_analysis" in record_data:
            response_data["ai_analysis"] = record_data["ai_analysis"]

    return response_data
