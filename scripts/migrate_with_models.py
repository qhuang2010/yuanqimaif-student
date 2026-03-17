"""
使用 SQLAlchemy 模型创建 PostgreSQL 表结构并迁移数据
"""
import sys
import os
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

import sqlite3
import json
from datetime import datetime

from src.database.connection import engine, Base, SessionLocal
from src.database.models import User, Patient, Practitioner, MedicalRecord

def migrate_with_models():
    """使用 SQLAlchemy 模型创建表并迁移数据"""

    # 1. 创建所有表
    print("创建表结构...")
    Base.metadata.create_all(bind=engine)
    print("✓ 表结构创建完成")

    # 2. 连接 SQLite
    sqlite_conn = sqlite3.connect('sql_app.db')
    sqlite_cursor = sqlite_conn.cursor()

    # 3. 获取 PostgreSQL session
    db = SessionLocal()

    try:
        # 迁移 Users
        print("\n迁移 Users...")
        sqlite_cursor.execute("SELECT id, username, email, hashed_password, is_active, created_at FROM users")
        users_data = sqlite_cursor.fetchall()

        for user_row in users_data:
            user = User(
                id=user_row[0],
                username=user_row[1],
                email=user_row[2],
                hashed_password=user_row[3],
                is_active=bool(user_row[4]),
                created_at=datetime.fromisoformat(user_row[5]) if user_row[5] else datetime.now(),
                role='admin' if user_row[1] == 'admin' else 'practitioner'
            )
            db.add(user)

        db.commit()
        print(f"✓ 迁移了 {len(users_data)} 个用户")

        # 迁移 Practitioners
        print("\n迁移 Practitioners...")
        sqlite_cursor.execute("SELECT id, name, role, created_at FROM practitioners")
        practitioners_data = sqlite_cursor.fetchall()

        for prac_row in practitioners_data:
            practitioner = Practitioner(
                id=prac_row[0],
                name=prac_row[1],
                role=prac_row[2] if prac_row[2] else 'teacher',
                created_at=datetime.fromisoformat(prac_row[3]) if prac_row[3] else datetime.now()
            )
            db.add(practitioner)

        db.commit()
        print(f"✓ 迁移了 {len(practitioners_data)} 个医生")

        # 迁移 Patients
        print("\n迁移 Patients...")
        sqlite_cursor.execute("SELECT id, name, age, gender, phone, created_at, updated_at FROM patients")
        patients_data = sqlite_cursor.fetchall()

        for patient_row in patients_data:
            patient = Patient(
                id=patient_row[0],
                name=patient_row[1],
                age=patient_row[2],
                gender=patient_row[3],
                phone=patient_row[4],
                created_at=datetime.fromisoformat(patient_row[5]) if patient_row[5] else datetime.now(),
                updated_at=datetime.fromisoformat(patient_row[6]) if patient_row[6] else datetime.now()
            )
            db.add(patient)

        db.commit()
        print(f"✓ 迁移了 {len(patients_data)} 个患者")

        # 迁移 Medical Records
        print("\n迁移 Medical Records...")
        sqlite_cursor.execute("""
            SELECT id, patient_id, practitioner_id, user_id, visit_date,
                   complaint, diagnosis, data, created_at, updated_at
            FROM medical_records
        """)
        records_data = sqlite_cursor.fetchall()

        for record_row in records_data:
            # 解析 JSON 数据
            data_json = json.loads(record_row[7]) if record_row[7] else {}

            record = MedicalRecord(
                id=record_row[0],
                patient_id=record_row[1],
                practitioner_id=record_row[2],
                user_id=record_row[3],
                visit_date=datetime.fromisoformat(record_row[4]) if record_row[4] else datetime.now(),
                complaint=record_row[5],
                diagnosis=record_row[6],
                data=data_json,
                created_at=datetime.fromisoformat(record_row[8]) if record_row[8] else datetime.now(),
                updated_at=datetime.fromisoformat(record_row[9]) if record_row[9] else datetime.now()
            )
            db.add(record)

        db.commit()
        print(f"✓ 迁移了 {len(records_data)} 条病历记录")

        # 更新序列
        print("\n更新序列...")
        db.execute("SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));")
        db.execute("SELECT setval('practitioners_id_seq', (SELECT MAX(id) FROM practitioners));")
        db.execute("SELECT setval('patients_id_seq', (SELECT MAX(id) FROM patients));")
        db.execute("SELECT setval('medical_records_id_seq', (SELECT MAX(id) FROM medical_records));")
        db.commit()
        print("✓ 序列更新完成")

        print("\n✅ 数据迁移完成！")

    except Exception as e:
        print(f"❌ 错误: {e}")
        db.rollback()
        raise
    finally:
        sqlite_cursor.close()
        sqlite_conn.close()
        db.close()

if __name__ == "__main__":
    migrate_with_models()
