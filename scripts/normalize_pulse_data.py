"""
标准化脉象数据格式
将数据库中的脉象数据转换为九宫格标准格式
"""
import sys
import os
import json

sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from src.database.connection import SessionLocal
from src.database.models import MedicalRecord

# 九宫格标准位置
STANDARD_POSITIONS = [
    "cun-fu", "guan-fu", "chi-fu",
    "cun-zhong", "guan-zhong", "chi-zhong",
    "cun-chen", "guan-chen", "chi-chen"
]

# 位置映射关系
POSITION_MAPPING = {
    "left-cun-fu": "cun-fu",
    "left-guan-fu": "guan-fu",
    "left-chi-fu": "chi-fu",
    "left-cun-zhong": "cun-zhong",
    "left-guan-zhong": "guan-zhong",
    "left-chi-zhong": "chi-zhong",
    "left-cun-chen": "cun-chen",
    "left-guan-chen": "guan-chen",
    "left-chi-chen": "chi-chen",
    "right-cun-fu": "cun-fu",
    "right-guan-fu": "guan-fu",
    "right-chi-fu": "chi-fu",
    "right-cun-zhong": "cun-zhong",
    "right-guan-zhong": "guan-zhong",
    "right-chi-zhong": "chi-zhong",
    "right-cun-chen": "cun-chen",
    "right-guan-chen": "guan-chen",
    "right-chi-chen": "chi-chen",
}

def normalize_pulse_grid(pulse_grid):
    """标准化脉象数据"""
    if not pulse_grid:
        return {pos: "不应" for pos in STANDARD_POSITIONS}

    # 创建标准格式的脉象数据
    normalized = {}

    # 先填充所有位置为"不应"
    for pos in STANDARD_POSITIONS:
        normalized[pos] = "不应"

    # 映射现有数据
    for key, value in pulse_grid.items():
        if key in POSITION_MAPPING:
            standard_pos = POSITION_MAPPING[key]
            if value and value.strip():
                normalized[standard_pos] = value
        elif key in STANDARD_POSITIONS:
            # 已经是标准格式
            if value and value.strip():
                normalized[key] = value

    return normalized

def normalize_all_records(dry_run=False):
    """标准化所有记录的脉象数据"""
    db = SessionLocal()

    try:
        records = db.query(MedicalRecord).all()
        print(f"找到 {len(records)} 条记录")

        updated = 0
        for record in records:
            if not record.data:
                continue

            data = record.data
            if 'pulse_grid' in data:
                old_pulse = data['pulse_grid']
                new_pulse = normalize_pulse_grid(old_pulse)

                if old_pulse != new_pulse:
                    print(f"\n记录 ID {record.id}:")
                    print(f"  原格式: {json.dumps(old_pulse, ensure_ascii=False)}")
                    print(f"  新格式: {json.dumps(new_pulse, ensure_ascii=False)}")

                    if not dry_run:
                        data['pulse_grid'] = new_pulse
                        record.data = data
                        updated += 1

        if dry_run:
            print(f"\n[预览模式] 将更新 {updated} 条记录")
            db.rollback()
        else:
            db.commit()
            print(f"\n成功更新 {updated} 条记录")

    except Exception as e:
        print(f"错误: {e}")
        db.rollback()
        raise
    finally:
        db.close()

if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser(description='标准化脉象数据格式')
    parser.add_argument('--dry-run', action='store_true', help='预览模式，不实际修改数据')

    args = parser.parse_args()

    normalize_all_records(dry_run=args.dry_run)
