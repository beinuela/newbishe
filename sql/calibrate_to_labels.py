import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # 基于截图地图标号(高德POI)进行二次精准校准
    # 中心点(图书馆/圆楼)设定为 [113.5098, 34.8142]
    
    updates = [
        # 1. 中心应急仓库 - 位于科学大道门内，行政楼/后勤区域
        (1, 34.8115, 113.5098),
        # 2. 第一教学楼 - 位于图书馆东南侧
        (2, 34.8130, 113.5120),
        # 3. 1号宿舍楼 - 对应截图右上角红框 "1号学生公寓"
        (3, 34.8182, 34.8182, 113.5148), # Wait, fix syntax error in tuple
    ]
    
    # Re-writing with clean tuples
    # 基于和用户确认后的截图标签进行精准对齐
    location_data = [
        {"id": 1, "name": "中心应急仓库", "lat": 34.8115, "lng": 113.5098},
        {"id": 2, "name": "第一教学楼", "lat": 34.8130, "lng": 113.5120},
        {"id": 3, "name": "1号宿舍楼", "lat": 34.8182, "lng": 113.5148}, # 右上角红框 "1号学生公寓"
        {"id": 4, "name": "逸夫图书馆", "lat": 34.8142, "lng": 113.5098}, # 校园轮廓中心
        {"id": 5, "name": "清苑餐厅", "lat": 34.8145, "lng": 113.5142},   # 对应右下角清苑餐厅标注
        {"id": 6, "name": "莘苑餐厅", "lat": 34.8180, "lng": 113.5055},   # 左上角生活区餐厅
        {"id": 7, "name": "体育馆", "lat": 34.8125, "lng": 113.5130},
        {"id": 8, "name": "经济与管理学院", "lat": 34.8142, "lng": 113.5110},
        {"id": 9, "name": "2号宿舍楼", "lat": 34.8182, "lng": 113.5135},
        {"id": 10, "name": "3号宿舍楼", "lat": 34.8168, "lng": 113.5055},  # 左侧 "3号楼"
    ]
    
    for item in location_data:
        cursor.execute(
            "UPDATE location SET latitude=%s, longitude=%s WHERE id=%s",
            (item['lat'], item['lng'], item['id'])
        )
        print(f"✅ 校准: {item['name']} -> ({item['lat']}, {item['lng']})")
    
    conn.commit()
    print("\n🎉 坐标已根据截图中的高德地图标注完成二次校准!")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
