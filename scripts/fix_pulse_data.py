"""
使用 SQL 直接更新脉象数据
"""
import sqlite3
import json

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
    if not pulse_grid or not isinstance(pulse_grid, dict):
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
            if value and str(value).strip() and str(value).strip() not in ['', '无']:
                normalized[standard_pos] = str(value).strip()
            elif str(value).strip() == '无':
                normalized[standard_pos] = "不应"
        elif key in STANDARD_POSITIONS:
            # 已经是标准格式
            if value and str(value).strip():
                normalized[key] = str(value).strip()

    return normalized

def fix_all_records():
    """修复所有记录"""
    conn = sqlite3.connect('sql_app.db')
    cursor = conn.cursor()

    try:
        # 获取所有记录
        cursor.execute("SELECT id, data FROM medical_records")
        records = cursor.fetchall()

        print(f"找到 {len(records)} 条记录")
        updated = 0

        for record_id, data_json in records:
            try:
                data = json.loads(data_json)

                if 'pulse_grid' in data:
                    old_pulse = data['pulse_grid']
                    new_pulse = normalize_pulse_grid(old_pulse)

                    # 检查是否需要更新
                    if old_pulse != new_pulse:
                        data['pulse_grid'] = new_pulse
                        new_data_json = json.dumps(data, ensure_ascii=False)

                        cursor.execute(
                            "UPDATE medical_records SET data = ? WHERE id = ?",
                            (new_data_json, record_id)
                        )
                        updated += 1
                        print(f"更新记录 ID {record_id}")

            except Exception as e:
                print(f"处理记录 {record_id} 时出错: {e}")
                continue

        conn.commit()
        print(f"\n成功更新 {updated} 条记录")

    except Exception as e:
        print(f"错误: {e}")
        conn.rollback()
        raise
    finally:
        conn.close()

if __name__ == "__main__":
    fix_all_records()
