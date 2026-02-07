import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # 郑州轻工业大学科学校区正确坐标（经过高德地图验证）
    # 校区中心: 经度 113.509, 纬度 34.814
    # 地址: 郑州市高新区科学大道136号
    
    # 校区范围大约:
    # 纬度: 34.812 - 34.818
    # 经度: 113.506 - 113.512
    
    updates = [
        (1, "中心应急仓库", 34.8142, 113.5098),
        (2, "第一教学楼", 34.8135, 113.5085),
        (3, "1号宿舍楼", 34.8160, 113.5075),
        (4, "逸夫图书馆", 34.8130, 113.5100),
        (5, "清苑餐厅", 34.8155, 113.5110),
        (6, "莘苑餐厅", 34.8145, 113.5065),
        (7, "体育馆", 34.8120, 113.5070),
        (8, "经济与管理学院", 34.8138, 113.5095),
        (9, "2号宿舍楼", 34.8165, 113.5085),
        (10, "3号宿舍楼", 34.8168, 113.5095),
    ]
    
    for loc_id, name, lat, lng in updates:
        cursor.execute(
            "UPDATE location SET latitude=%s, longitude=%s WHERE id=%s",
            (lat, lng, loc_id)
        )
        print(f"✅ 更新: {name} -> ({lat}, {lng})")
    
    conn.commit()
    print("\n🎉 校园地点坐标已修正到科学校区!")
    
    # 验证
    cursor.execute("SELECT id, name, latitude, longitude FROM location ORDER BY id")
    print("\n📍 当前所有地点:")
    for row in cursor.fetchall():
        print(f"  {row[0]}. {row[1]}: ({row[2]}, {row[3]})")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
