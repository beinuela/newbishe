import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # 校区中心: 经度 113.5093, 纬度 34.8109
    
    updates = [
        (1, "中心应急仓库", 34.8109, 113.5093),
        (2, "第一教学楼", 34.8100, 113.5085),
        (3, "1号宿舍楼", 34.8125, 113.5075),
        (4, "逸夫图书馆", 34.8095, 113.5100),
        (5, "清苑餐厅", 34.8120, 113.5110),
        (6, "莘苑餐厅", 34.8115, 113.5065),
        (7, "体育馆", 34.8080, 113.5070),
        (8, "经济与管理学院", 34.8105, 113.5095),
        (9, "2号宿舍楼", 34.8130, 113.5085),
        (10, "3号宿舍楼", 34.8135, 113.5095),
    ]
    
    for loc_id, name, lat, lng in updates:
        cursor.execute(
            "UPDATE location SET latitude=%s, longitude=%s WHERE id=%s",
            (lat, lng, loc_id)
        )
        print(f"✅ Updated: {name} -> ({lat}, {lng})")
    
    conn.commit()
    print("\n🎉 Campus coordinates shifted South to correct campus area!")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
