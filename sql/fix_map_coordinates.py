import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # 郑州轻工业大学科学校区正确坐标
    # 科学校区中心: 经度 113.50984, 纬度 34.81424
    # 地址: 郑州市高新区科学大道136号
    
    updates = [
        # 中心仓库 - 科学校区中心位置
        ("UPDATE location SET latitude=34.81424, longitude=113.50984 WHERE id=1", "科学校区中心仓库"),
        # 第一教学楼 - 向东偏移
        ("UPDATE location SET latitude=34.81380, longitude=113.51150 WHERE id=2", "第一教学楼"),
        # 宿舍1号楼 - 向北偏移
        ("UPDATE location SET latitude=34.81580, longitude=113.50850 WHERE id=3", "宿舍1号楼"),
    ]
    
    for sql, name in updates:
        cursor.execute(sql)
        print(f"Updated: {name}")
    
    conn.commit()
    print("\n✅ All location coordinates updated successfully!")
    
    # 验证更新结果
    cursor.execute("SELECT id, name, latitude, longitude FROM location")
    print("\n📍 Updated locations:")
    for row in cursor.fetchall():
        print(f"  {row[0]}. {row[1]}: ({row[2]}, {row[3]})")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
