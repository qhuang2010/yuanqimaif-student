import sys, os
sys.path.append(os.path.dirname(os.path.abspath(__file__)))
from src.database.connection import SessionLocal
from src.services.record_service import get_patient_history

db = SessionLocal()
print("Patient 5 (陈强) History:")
print(get_patient_history(db, 5))

from sqlalchemy.orm import Session
from src.database.models import MedicalRecord, Patient
print("\nDirect Query for Patient 5 records:")
records = db.query(MedicalRecord).filter(MedicalRecord.patient_id == 5).all()
for r in records:
    print(r.id, r.patient_id, r.visit_date, r.complaint)

print("\nHmm, let's see why '陈强 (ID 5)' gets record 3? Let's check patients:")
patients = db.query(Patient).all()
for p in patients:
    print(p.id, p.name)
