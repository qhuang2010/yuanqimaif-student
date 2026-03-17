import sys, os
sys.path.append(os.path.dirname(os.path.abspath(__file__)))
from src.database.connection import SessionLocal
from src.database.models import MedicalRecord
from src.services.record_service import get_record_by_id

db = SessionLocal()
print("Record 2:", get_record_by_id(db, 2))
print("Record 3:", get_record_by_id(db, 3))
