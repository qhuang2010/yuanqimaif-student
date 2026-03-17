#!/usr/bin/env python3
import sqlite3
import psycopg2
from psycopg2.extras import Json
import json

# 连接SQLite
sqlite_conn = sqlite3.connect('sql_app.db')
sqlite_conn.row_factory = sqlite3.Row
sqlite_cur = sqlite_conn.cursor()

# 连接PostgreSQL
try:
    pg_conn = psycopg2.connect(
        host='localhost',
        database='chinesemed',
        user='postgres',
        password='123456',
        port=5432
    )
    pg_cur = pg_conn.cursor()
    print('PostgreSQL连接成功')
except Exception as e:
    print(f'PostgreSQL连接失败: {e}')
    exit(1)

# 删除旧表（如果存在）
print('删除旧表...')
pg_cur.execute('DROP TABLE IF EXISTS medical_records CASCADE;')
pg_cur.execute('DROP TABLE IF EXISTS record_permissions CASCADE;')
pg_cur.execute('DROP TABLE IF EXISTS patients CASCADE;')
pg_cur.execute('DROP TABLE IF EXISTS practitioners CASCADE;')
pg_cur.execute('DROP TABLE IF EXISTS users CASCADE;')
pg_conn.commit()

# 创建表结构
print('创建表结构...')

pg_cur.execute('''
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    real_name VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(20),
    organization VARCHAR(200),
    account_type VARCHAR(20) DEFAULT 'practitioner',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
''')

pg_cur.execute('''
CREATE TABLE patients (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    pinyin VARCHAR(200),
    phone VARCHAR(20),
    gender VARCHAR(10),
    age INTEGER,
    creator_id INTEGER REFERENCES users(id),
    info JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    uuid VARCHAR(36) UNIQUE NOT NULL,
    sync_status VARCHAR(20),
    last_synced_at TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);
''')

pg_cur.execute('''
CREATE TABLE practitioners (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    role VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    uuid VARCHAR(36) UNIQUE NOT NULL,
    sync_status VARCHAR(20),
    last_synced_at TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);
''')

pg_cur.execute('''
CREATE TABLE medical_records (
    id SERIAL PRIMARY KEY,
    patient_id INTEGER NOT NULL REFERENCES patients(id),
    practitioner_id INTEGER REFERENCES practitioners(id),
    user_id INTEGER REFERENCES users(id),
    visit_date TIMESTAMP NOT NULL,
    complaint TEXT,
    diagnosis TEXT,
    data JSONB NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    uuid VARCHAR(36) UNIQUE NOT NULL,
    sync_status VARCHAR(20),
    last_synced_at TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);
''')

pg_cur.execute('''
CREATE TABLE record_permissions (
    id SERIAL PRIMARY KEY,
    record_id INTEGER NOT NULL REFERENCES medical_records(id) ON DELETE CASCADE,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    permission_type VARCHAR(20) NOT NULL,
    granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(record_id, user_id)
);
''')

pg_conn.commit()
print('表结构创建完成')

# 迁移数据
print('开始迁移数据...')

# 迁移users
print('迁移users表...')
sqlite_cur.execute('SELECT * FROM users')
users = sqlite_cur.fetchall()
for user in users:
    pg_cur.execute('''
        INSERT INTO users (id, username, hashed_password, role, is_active, real_name, email, phone, organization, account_type, created_at, updated_at)
        VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
    ''', (user['id'], user['username'], user['hashed_password'], user['role'], bool(user['is_active']),
          user['real_name'], user['email'], user['phone'], user['organization'], user['account_type'],
          user['created_at'], user['updated_at']))
print(f'迁移了 {len(users)} 个用户')

# 迁移practitioners
print('迁移practitioners表...')
sqlite_cur.execute('SELECT * FROM practitioners')
practitioners = sqlite_cur.fetchall()
for p in practitioners:
    pg_cur.execute('''
        INSERT INTO practitioners (id, name, role, created_at, uuid, sync_status, last_synced_at, is_deleted)
        VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
    ''', (p['id'], p['name'], p['role'], p['created_at'], p['uuid'], p['sync_status'], p['last_synced_at'], bool(p['is_deleted']) if p['is_deleted'] is not None else False))
print(f'迁移了 {len(practitioners)} 个医师')

# 迁移patients
print('迁移patients表...')
sqlite_cur.execute('SELECT * FROM patients')
patients = sqlite_cur.fetchall()
for patient in patients:
    info_json = json.loads(patient['info']) if patient['info'] else None
    pg_cur.execute('''
        INSERT INTO patients (id, name, pinyin, phone, gender, age, creator_id, info, created_at, updated_at, uuid, sync_status, last_synced_at, is_deleted)
        VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
    ''', (patient['id'], patient['name'], patient['pinyin'], patient['phone'], patient['gender'], patient['age'],
          patient['creator_id'], Json(info_json), patient['created_at'], patient['updated_at'], patient['uuid'],
          patient['sync_status'], patient['last_synced_at'], bool(patient['is_deleted']) if patient['is_deleted'] is not None else False))
print(f'迁移了 {len(patients)} 个患者')

# 迁移medical_records
print('迁移medical_records表...')
sqlite_cur.execute('SELECT * FROM medical_records')
records = sqlite_cur.fetchall()
for record in records:
    data_json = json.loads(record['data']) if record['data'] else {}
    pg_cur.execute('''
        INSERT INTO medical_records (id, patient_id, practitioner_id, user_id, visit_date, complaint, diagnosis, data, created_at, updated_at, uuid, sync_status, last_synced_at, is_deleted)
        VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
    ''', (record['id'], record['patient_id'], record['practitioner_id'], record['user_id'], record['visit_date'],
          record['complaint'], record['diagnosis'], Json(data_json), record['created_at'], record['updated_at'],
          record['uuid'], record['sync_status'], record['last_synced_at'], bool(record['is_deleted']) if record['is_deleted'] is not None else False))
print(f'迁移了 {len(records)} 条病历')

# 迁移record_permissions
print('迁移record_permissions表...')
sqlite_cur.execute('SELECT * FROM record_permissions')
permissions = sqlite_cur.fetchall()
for perm in permissions:
    pg_cur.execute('''
        INSERT INTO record_permissions (id, record_id, user_id, permission_type, granted_at)
        VALUES (%s, %s, %s, %s, %s)
    ''', (perm['id'], perm['record_id'], perm['user_id'], perm['permission_type'], perm['granted_at']))
print(f'迁移了 {len(permissions)} 条权限记录')

# 更新序列
print('更新序列...')
pg_cur.execute("SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));")
pg_cur.execute("SELECT setval('patients_id_seq', (SELECT MAX(id) FROM patients));")
pg_cur.execute("SELECT setval('practitioners_id_seq', (SELECT MAX(id) FROM practitioners));")
pg_cur.execute("SELECT setval('medical_records_id_seq', (SELECT MAX(id) FROM medical_records));")
pg_cur.execute("SELECT setval('record_permissions_id_seq', (SELECT MAX(id) FROM record_permissions));")

pg_conn.commit()
print('数据迁移完成！')

# 验证数据
pg_cur.execute('SELECT COUNT(*) FROM users')
print(f'PostgreSQL中用户数: {pg_cur.fetchone()[0]}')
pg_cur.execute('SELECT COUNT(*) FROM patients')
print(f'PostgreSQL中患者数: {pg_cur.fetchone()[0]}')
pg_cur.execute('SELECT COUNT(*) FROM medical_records')
print(f'PostgreSQL中病历数: {pg_cur.fetchone()[0]}')
pg_cur.execute('SELECT COUNT(*) FROM practitioners')
print(f'PostgreSQL中医师数: {pg_cur.fetchone()[0]}')

sqlite_conn.close()
pg_conn.close()
print('迁移完成，连接已关闭')

