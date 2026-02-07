import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # 根据截图分析，当前标记在校区北边（万科城湖心岛附近）
    # 实际校区主体在南边，标注有"郑州轻工业大学科学校区"的绿色区域
    
    # 郑州轻工业大学科学校区各建筑物坐标（根据高德地图校对）
    # 校区南北跨度约800米，东西跨度约600米
    # 校区中心大约在: 113.528, 34.795
    
    # 更新现有地点坐标（不删除，避免外键约束问题）
    updates = [
        # id, name, latitude, longitude
        (1, "中心应急仓库", 34.7945, 113.5285),
        (2, "第一教学楼", 34.7940, 113.5290),
        (3, "1号宿舍楼", 34.7975, 113.5260),
    ]
    
    for loc_id, name, lat, lng in updates:
        cursor.execute(
            "UPDATE location SET name=%s, latitude=%s, longitude=%s WHERE id=%s",
            (name, lat, lng, loc_id)
        )
        print(f"✅ 更新: {name} -> ({lat}, {lng})")
    
    # 检查是否需要添加新地点
    cursor.execute("SELECT COUNT(*) FROM location")
    count = cursor.fetchone()[0]
    
    if count < 6:
        # 添加更多校园建筑
        new_locations = [
            ("逸夫图书馆", "科学校区图书馆", 34.7935, 113.5270),
            ("清苑餐厅", "科学校区东餐厅", 34.7960, 113.5300),
            ("莘苑餐厅", "科学校区西餐厅", 34.7950, 113.5250),
            ("体育馆", "科学校区体育中心", 34.7925, 113.5255),
            ("经济与管理学院", "科学校区学院楼", 34.7938, 113.5280),
        ]
        
        for name, address, lat, lng in new_locations:
            try:
                cursor.execute(
                    "INSERT INTO location (name, address, latitude, longitude) VALUES (%s, %s, %s, %s)",
                    (name, address, lat, lng)
                )
                print(f"✅ 新增: {name} ({lat}, {lng})")
            except Exception as e:
                print(f"⚠️ 跳过 {name}: {e}")
    
    conn.commit()
    print("\n🎉 校园地点坐标更新完成!")
    
    # 验证
    cursor.execute("SELECT id, name, latitude, longitude FROM location ORDER BY id")
    print("\n📍 当前所有地点:")
    for row in cursor.fetchall():
        print(f"  {row[0]}. {row[1]}: ({row[2]}, {row[3]})")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
