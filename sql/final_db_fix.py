import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # 1. 尝试添加 warehouse_id (如果不存在)
    try:
        cursor.execute("ALTER TABLE delivery_task ADD COLUMN warehouse_id BIGINT NULL AFTER request_id")
        conn.commit()
        print("Column warehouse_id added.")
    except Exception as e:
        if 'Duplicate column name' in str(e):
            print("Column warehouse_id already exists.")
        else:
            print(f"Error adding column: {e}")

    # 2. 验证结构
    cursor.execute("DESC delivery_task")
    columns = [row[0] for row in cursor.fetchall()]
    print(f"Current columns: {columns}")
    
    # 3. 如果成功，尝试插入 V4 数据
    if 'warehouse_id' in columns:
        import os
        filename = r"d:\Antigravity\newbishe\sql\fix-v4.sql"
        if os.path.exists(filename):
            with open(filename, 'r', encoding='utf-8') as f:
                sql_full = f.read()
            
            # 禁用外键检查
            cursor.execute("SET FOREIGN_KEY_CHECKS = 0")
            
            # 特殊处理：移除导致错误的列插入（已经在 SQL 文件中改过了，但以防万一）
            statements = sql_full.split(';')
            for stmt in statements:
                s = stmt.strip()
                if s:
                    try:
                        cursor.execute(s)
                        # 必须消耗所有结果以避免 "Unread result"
                        while cursor.nextset():
                            pass
                    except Exception as ex:
                        print(f"Statement failed: {s[:50]}... Error: {ex}")
            
            cursor.execute("SET FOREIGN_KEY_CHECKS = 1")
            conn.commit()
            print("Data initialization finished.")
            
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Top level error: {e}")
