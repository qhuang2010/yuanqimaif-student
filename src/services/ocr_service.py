"""OCR service for prescription image recognition.

Uses a dedicated OCR vision model for patient-info extraction when configured.
Falls back to generic vision models, RapidOCR, then mock data.
"""

import base64
import io
import json
import os
import logging
import requests
from dotenv import load_dotenv

logger = logging.getLogger(__name__)
load_dotenv()

# Vision model mapping per provider
_VISION_MODELS = {
    "kimi": "kimi-k2.5",
    "moonshot": "kimi-k2.5",
    "anthropic": None,  # Claude uses same model for vision
    "openai": "gpt-4o",
    "dashscope": "qwen-vl-ocr-latest",
    "aliyun": "qwen-vl-ocr-latest",
}

_SYSTEM_PROMPT = """你是一位中医处方识别专家。请仔细识别这张手写处方图片中的患者基本信息。
注意：只需要识别患者信息部分，不需要识别药物处方内容。

处方通常在顶部有患者信息栏，包含姓名、性别、年龄、日期、诊断等字段。
请仔细辨认手写字迹，尽力识别这些字段的值。

你的任务是“结构化抽取”，不是全文转写。请优先识别以下字段：
1. name：患者姓名
2. gender：男/女
3. age：年龄，保留原文，如“46”或“46岁”
4. date：就诊日期
5. diagnosis：主诉或诊断栏内容，前端会把它当作“主诉”使用

严格忽略以下内容：
- 药物名称
- 剂量
- 煎服方法
- 方剂正文

请严格按以下 JSON 格式返回，不要输出任何其他文字：
{
  "patient_info": {
    "name": "患者姓名",
    "gender": "性别",
    "age": "年龄",
    "date": "就诊日期",
    "diagnosis": "诊断/主诉"
  }
}

注意：
- 手写字迹可能潦草，请尽力识别
- 如果某个字段无法识别，填写空字符串""
- 只返回患者信息，不要返回药物
- diagnosis 尽量短，只保留患者主诉/诊断那一栏，不要把整段正文抄进去
- 当前图片只会提供处方顶部患者信息区，请不要猜测下方处方正文"""


class OCRService:
    def __init__(self):
        ocr_api_key = (os.getenv("OCR_API_KEY") or os.getenv("DASHSCOPE_API_KEY") or "").strip()
        if ocr_api_key:
            self._api_key = ocr_api_key
            self._api_url = (
                os.getenv("OCR_API_URL")
                or os.getenv("DASHSCOPE_BASE_URL")
                or "https://dashscope-intl.aliyuncs.com/compatible-mode/v1"
            )
            self._provider = (os.getenv("OCR_PROVIDER") or "dashscope").lower()
            self._model = os.getenv("OCR_MODEL") or _VISION_MODELS.get(self._provider) or ""
        else:
            self._api_key = os.getenv("LLM_API_KEY", "").strip()
            self._api_url = os.getenv("LLM_API_URL", "")
            self._provider = os.getenv("LLM_PROVIDER", "openai").lower()
            self._model = os.getenv("LLM_MODEL", "")
        self._min_pixels = int(os.getenv("OCR_MIN_PIXELS", "3072"))
        self._max_pixels = int(os.getenv("OCR_MAX_PIXELS", str(32 * 32 * 8192)))
        self._patient_info_crop_ratio = float(os.getenv("OCR_PATIENT_INFO_CROP_RATIO", "0.28"))
        self._rapid = None
        try:
            from rapidocr_onnxruntime import RapidOCR
            self._rapid = RapidOCR()
        except ImportError:
            pass

    def detect_regions(self, image_bytes: bytes) -> dict:
        """Main entry: try Vision LLM first, fall back to RapidOCR, then mock."""
        from PIL import Image
        img = Image.open(io.BytesIO(image_bytes)).convert("RGB")
        w, h = img.size

        # Try Vision LLM
        if self._api_key:
            try:
                llm_result = self._extract_patient_info_from_top_region(img)
                if llm_result:
                    return {**llm_result, "image_width": w, "image_height": h, "method": "llm"}
            except Exception as e:
                logger.warning(f"Vision LLM failed, falling back: {e}")
                print(f"[OCR] Vision LLM error: {e}")
                # Fall through to RapidOCR instead of returning error

        # Fallback: RapidOCR
        if self._rapid:
            result = self._detect_rapid(image_bytes, w, h)
            result["method"] = "rapid"
            return result

        result = self._mock_regions()
        result["method"] = "mock"
        return result

    def _extract_patient_info_from_top_region(self, img) -> dict | None:
        ratio = min(max(self._patient_info_crop_ratio, 0.12), 0.5)
        label = f"top_{int(ratio * 100)}"
        cropped_bytes = self._crop_image_bytes(img, ratio)
        parsed = self._call_vision_llm(cropped_bytes, crop_label=label)
        if parsed:
            parsed["crop_strategy"] = label
        return parsed

    @staticmethod
    def _crop_image_bytes(img, ratio: float) -> bytes:
        from PIL import Image
        if ratio >= 0.999:
            cropped = img
        else:
            width, height = img.size
            crop_height = max(1, int(height * ratio))
            cropped = img.crop((0, 0, width, crop_height))

        output = io.BytesIO()
        cropped.save(output, format="JPEG", quality=95)
        return output.getvalue()

    def _call_vision_llm(self, image_bytes: bytes, crop_label: str = "full_image") -> dict | None:
        """Call Vision LLM to recognize handwritten prescription."""
        b64 = base64.b64encode(image_bytes).decode("utf-8")
        media_type = "image/jpeg"

        vision_model = (
            os.getenv("LLM_VISION_MODEL")
            or self._model
            or _VISION_MODELS.get(self._provider)
        )
        print(f"[OCR] Using vision model: {vision_model}, provider: {self._provider}")

        if self._provider == "anthropic":
            return self._call_anthropic_vision(b64, media_type, vision_model)

        api_url = self._normalize_api_url(self._api_url)
        content = self._build_openai_compatible_content(b64, media_type, vision_model, crop_label)

        # OpenAI-compatible API (Kimi, GPT-4o, etc.)
        headers = {
            "Authorization": f"Bearer {self._api_key}",
            "Content-Type": "application/json",
        }
        payload = {
            "model": vision_model,
            "messages": [
                {"role": "user", "content": content},
            ],
        }

        resp = requests.post(
            api_url, headers=headers, json=payload, timeout=90
        )
        if resp.status_code != 200:
            error_body = resp.text[:500]
            print(f"[OCR] API error {resp.status_code}: {error_body}")
            raise Exception(f"{resp.status_code}: {error_body}")
        text = resp.json()["choices"][0]["message"]["content"]
        print(f"[OCR] LLM response: {text[:500]}")
        parsed = self._parse_llm_response(text)
        if parsed is not None:
            parsed["provider"] = self._provider
            parsed["model"] = vision_model
        return parsed

    def _build_openai_compatible_content(self, b64: str, media_type: str, model: str, crop_label: str) -> list[dict]:
        image_part = {
            "type": "image_url",
            "image_url": {
                "url": f"data:{media_type};base64,{b64}"
            },
        }
        if self._is_dashscope_ocr_model(model):
            image_part["min_pixels"] = self._min_pixels
            image_part["max_pixels"] = self._max_pixels

        return [
            {
                "type": "text",
                "text": _SYSTEM_PROMPT + f"\n\n当前提供的是处方图片的 `{crop_label}` 区域。请优先识别患者信息栏，并严格输出 JSON。",
            },
            image_part,
        ]

    def _is_dashscope_ocr_model(self, model: str | None) -> bool:
        if not model:
            return False
        provider = self._provider.lower()
        return provider in {"dashscope", "aliyun"} or model.startswith("qwen-vl-ocr")

    @staticmethod
    def _normalize_api_url(api_url: str) -> str:
        url = api_url.strip()
        if not url:
            return url
        if url.endswith("/chat/completions"):
            return url
        return url.rstrip("/") + "/chat/completions"

    def _call_anthropic_vision(self, b64: str, media_type: str, model: str) -> dict | None:
        from anthropic import Anthropic
        client = Anthropic(api_key=self._api_key)
        msg = client.messages.create(
            model=model,
            max_tokens=4096,
            system=_SYSTEM_PROMPT,
            messages=[{
                "role": "user",
                "content": [
                    {
                        "type": "image",
                        "source": {
                            "type": "base64",
                            "media_type": media_type,
                            "data": b64,
                        },
                    },
                    {"type": "text", "text": "请识别这张处方图片的内容。"},
                ],
            }],
        )
        parsed = self._parse_llm_response(msg.content[0].text)
        if parsed is not None:
            parsed["provider"] = self._provider
            parsed["model"] = model
        return parsed

    @staticmethod
    def _parse_llm_response(text: str) -> dict | None:
        """Extract JSON from LLM response text."""
        # Try to find JSON block
        text = text.strip()
        if "```json" in text:
            text = text.split("```json")[1].split("```")[0].strip()
        elif "```" in text:
            text = text.split("```")[1].split("```")[0].strip()

        try:
            data = json.loads(text)
        except json.JSONDecodeError:
            # Try to find { ... } in the text
            start = text.find("{")
            end = text.rfind("}") + 1
            if start >= 0 and end > start:
                data = json.loads(text[start:end])
            else:
                return None

        # Convert to patient_info format for frontend
        patient = data.get("patient_info", {})
        info = {}
        for field in ["name", "gender", "age", "date", "diagnosis"]:
            val = patient.get(field, "")
            if val:
                info[field] = val

        return {"patient_info": info, "llm": True}

    def _detect_rapid(self, image_bytes: bytes, w: int, h: int) -> dict:
        """Fallback: use RapidOCR for printed text in patient info area."""
        import numpy as np
        from PIL import Image
        img = Image.open(io.BytesIO(image_bytes)).convert("RGB")
        result, _ = self._rapid(np.array(img))
        # Best-effort: return raw text, frontend will show as-is
        info = {}
        full_lines = []
        if result:
            texts = [text.strip() for _, text, _ in result if text.strip()]
            full_lines = texts
            # Try to find common patterns
            for i, t in enumerate(texts):
                if "姓名" in t:
                    val = t.split("：")[-1].split(":")[-1].strip()
                    # Only use next line if it doesn't look like another label
                    if not val and i + 1 < len(texts) and "：" not in texts[i + 1] and ":" not in texts[i + 1]:
                        val = texts[i + 1].strip()
                    if val:
                        info["name"] = val
                elif "性别" in t:
                    val = t.split("：")[-1].split(":")[-1].strip()
                    if not val and i + 1 < len(texts) and "：" not in texts[i + 1] and ":" not in texts[i + 1]:
                        val = texts[i + 1].strip()
                    if val:
                        info["gender"] = val
                elif "年龄" in t:
                    val = t.split("：")[-1].split(":")[-1].strip()
                    if not val and i + 1 < len(texts) and "：" not in texts[i + 1] and ":" not in texts[i + 1]:
                        val = texts[i + 1].strip()
                    if val:
                        info["age"] = val
                elif "诊断" in t:
                    val = t.split("：")[-1].split(":")[-1].strip()
                    if not val and i + 1 < len(texts) and "：" not in texts[i + 1] and ":" not in texts[i + 1]:
                        val = texts[i + 1].strip()
                    if val:
                        info["diagnosis"] = val
        return {
            "patient_info": info,
            "full_text": "\n".join(full_lines),
            "image_width": w,
            "image_height": h,
            "provider": "rapidocr",
            "model": "RapidOCR",
        }

    @staticmethod
    def _mock_regions() -> dict:
        return {
            "patient_info": {
                "name": "张三", "gender": "男", "age": "45",
                "date": "2025-03-05", "diagnosis": "头痛眩晕",
            },
            "mock": True,
            "provider": "mock",
            "model": "mock",
        }
