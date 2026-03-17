import json
import os
import uuid
from datetime import datetime
from io import BytesIO

from fastapi import APIRouter, Depends, HTTPException, UploadFile, File, Form
from sqlalchemy.orm import Session
from PIL import Image

from src.database.connection import get_db
from src.database.models import User
from src.services import auth_service
from src.services.ocr_service import OCRService

router = APIRouter(
    prefix="/api/prescription",
    tags=["prescription"]
)

ocr_service = OCRService()

ALLOWED_TYPES = {"image/jpeg", "image/png", "image/webp", "image/bmp", "image/*", "application/octet-stream"}
MAX_SIZE = 10 * 1024 * 1024  # 10 MB
MAX_STORED_IMAGE_SIDE = 1400
STORED_IMAGE_QUALITY = 82

# Directory for saving annotation training data
ANNOTATION_DIR = os.path.join(
    os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))),
    "data", "annotations",
)
CROP_DIR = os.path.join(ANNOTATION_DIR, "medicine_crops")


@router.post("/recognize")
async def recognize_prescription(
    file: UploadFile = File(...),
    db: Session = Depends(get_db),
    current_user: User = Depends(auth_service.get_current_active_user),
):
    """Detect text regions with bounding boxes from prescription image."""
    if file.content_type not in ALLOWED_TYPES:
        raise HTTPException(
            status_code=400,
            detail="仅支持 JPEG、PNG、WebP、BMP 格式的图片",
        )

    contents = await file.read()
    if len(contents) > MAX_SIZE:
        raise HTTPException(status_code=400, detail="图片大小不能超过 10MB")

    try:
        result = ocr_service.detect_regions(contents)
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"识别失败: {str(e)}")


@router.post("/save-annotation")
async def save_annotation(
    file: UploadFile = File(...),
    annotations: str = Form(...),
    db: Session = Depends(get_db),
    current_user: User = Depends(auth_service.get_current_active_user),
):
    """Save image + human-corrected annotations for future training."""
    if file.content_type not in ALLOWED_TYPES:
        raise HTTPException(status_code=400, detail="仅支持图片格式")

    contents = await file.read()
    if len(contents) > MAX_SIZE:
        raise HTTPException(status_code=400, detail="图片大小不能超过 10MB")

    try:
        annotation_data = json.loads(annotations)
    except json.JSONDecodeError:
        raise HTTPException(status_code=400, detail="标注数据格式错误")

    try:
        os.makedirs(ANNOTATION_DIR, exist_ok=True)
        os.makedirs(CROP_DIR, exist_ok=True)
        file_id = f"{datetime.now().strftime('%Y%m%d_%H%M%S')}_{uuid.uuid4().hex[:8]}"
        image = Image.open(BytesIO(contents))
        image = image.convert("RGB")
        image.thumbnail((MAX_STORED_IMAGE_SIDE, MAX_STORED_IMAGE_SIDE), Image.Resampling.LANCZOS)
        width, height = image.size
        image_format = "jpeg"
        ext = ".jpg"
        image_info_from_client = annotation_data.get("image_info", {}) if isinstance(annotation_data, dict) else {}
        patient_info = annotation_data.get("patient_info", {}) if isinstance(annotation_data, dict) else {}
        patient_info_region = annotation_data.get("patient_info_region", {}) if isinstance(annotation_data, dict) else {}
        medicine_boxes = annotation_data.get("medicine_boxes", []) if isinstance(annotation_data, dict) else []
        model_info = annotation_data.get("model_info", {}) if isinstance(annotation_data, dict) else {}
        experience = annotation_data.get("experience", "") if isinstance(annotation_data, dict) else ""

        img_path = os.path.join(ANNOTATION_DIR, f"{file_id}{ext}")
        image.save(img_path, format="JPEG", quality=STORED_IMAGE_QUALITY, optimize=True)

        crop_records = []
        for idx, box in enumerate(medicine_boxes, start=1):
            try:
                x = float(box.get("x", 0))
                y = float(box.get("y", 0))
                bw = float(box.get("w", 0))
                bh = float(box.get("h", 0))
            except (TypeError, ValueError):
                continue

            left = max(0, min(width - 1, int(x * width)))
            top = max(0, min(height - 1, int(y * height)))
            right = max(left + 1, min(width, int((x + bw) * width)))
            bottom = max(top + 1, min(height, int((y + bh) * height)))
            crop = image.crop((left, top, right, bottom))
            crop_filename = f"{file_id}_med_{idx:02d}.png"
            crop_path = os.path.join(CROP_DIR, crop_filename)
            crop.save(crop_path, format="PNG")
            crop_records.append(
                {
                    "seq": box.get("seq", idx),
                    "file_name": crop_filename,
                    "bbox_normalized": {
                        "x": x,
                        "y": y,
                        "w": bw,
                        "h": bh,
                    },
                    "bbox_pixels": {
                        "left": left,
                        "top": top,
                        "right": right,
                        "bottom": bottom,
                    },
                    "label": {
                        "name": box.get("name", ""),
                        "dosage": box.get("dosage", ""),
                    },
                }
            )

        meta = {
            "file_id": file_id,
            "image_file": f"{file_id}{ext}",
            "image_info": {
                "file_name": f"{file_id}{ext}",
                "width": width,
                "height": height,
                "format": image_format,
                "mime_type": "image/jpeg",
                "created_at": datetime.now().isoformat(),
                "source": image_info_from_client.get("source", "android_app"),
                "stored_max_side": MAX_STORED_IMAGE_SIDE,
                "stored_quality": STORED_IMAGE_QUALITY,
            },
            "annotations": {
                "patient_info": patient_info,
                "patient_info_region": patient_info_region,
                "medicine_boxes": medicine_boxes,
                "experience": experience,
            },
            "training_samples": {
                "task": "handwritten_medicine_ocr",
                "crop_dir": "medicine_crops",
                "medicine_crops": crop_records,
            },
            "metadata": {
                "annotator_id": current_user.id,
                "annotator": current_user.username,
                "annotation_date": datetime.now().isoformat(),
                "version": "2.0",
                "model_provider": model_info.get("provider", ""),
                "model_name": model_info.get("model", ""),
                "crop_strategy": model_info.get("crop_strategy", ""),
            },
            # Backward compatibility for older consumers
            "user_id": current_user.id,
            "username": current_user.username,
            "created_at": datetime.now().isoformat(),
            "regions": annotation_data,
        }
        json_path = os.path.join(ANNOTATION_DIR, f"{file_id}.json")
        with open(json_path, "w", encoding="utf-8") as f:
            json.dump(meta, f, ensure_ascii=False, indent=2)

        return {"message": "标注数据已保存", "file_id": file_id}
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"保存失败: {str(e)}")
