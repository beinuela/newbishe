import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # 查看location表结构
    cursor.execute("DESCRIBE location")
    print("Location表结构:")
    for row in cursor.fetchall():
        print(f"  {row}")
    
    # 添加更多校园建筑（带type字段）
    new_locations = [
        ("逸夫图书馆", "科学校区图书馆", 34.7935, 113.5270, "公共设施"),
        ("清苑餐厅", "科学校区东餐厅", 34.7960, 113.5300, "餐厅"),
        ("莘苑餐厅", "科学校区西餐厅", 34.7950, 113.5250, "餐厅"),
        ("体育馆", "科学校区体育中心", 34.7925, 113.5255, "公共设施"),
        ("经济与管理学院", "科学校区学院楼", 34.7938, 113.5280, "教学楼"),
        ("2号宿舍楼", "科学校区学生公寓区", 34.7978, 113.5275, "宿舍"),
        ("3号宿舍楼", "科学校区学生公寓区", 34.7980, 113.5290, "宿舍"),
    ]
    
    for name, address, lat, lng, loc_type in new_locations:
        try:
            cursor.execute(
                "INSERT INTO location (name, address, latitude, longitude, type) VALUES (%s, %s, %s, %s, %s)",
                (name, address, lat, lng, loc_type)
            )
            print(f"✅ 新增: {name} ({lat}, {lng})")
        except Exception as e:
            print(f"⚠️ 跳过 {name}: {e}")
    
    conn.commit()
    print("\n🎉 校园地点添加完成!")
    
    # 验证
    cursor.execute("SELECT id, name, latitude, longitude FROM location ORDER BY id")
    print("\n📍 当前所有地点:")
    for row in cursor.fetchall():
        print(f"  {row[0]}. {row[1]}: ({row[2]}, {row[3]})")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
