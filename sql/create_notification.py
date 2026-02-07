import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # 创建通知表
    cursor.execute("""
    CREATE TABLE IF NOT EXISTS sys_notification (
        id BIGINT PRIMARY KEY AUTO_INCREMENT,
        user_id BIGINT NOT NULL COMMENT '接收用户ID',
        title VARCHAR(128) NOT NULL COMMENT '通知标题',
        content TEXT COMMENT '通知内容',
        type VARCHAR(32) NOT NULL DEFAULT 'SYSTEM' COMMENT '通知类型: SYSTEM/AUDIT/DELIVERY',
        is_read TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
        related_id BIGINT COMMENT '关联业务ID',
        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
        INDEX idx_user_read (user_id, is_read),
        INDEX idx_created (created_at)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内通知表'
    """)
    
    conn.commit()
    print("✅ 通知表创建成功!")
    
    # 验证
    cursor.execute("DESCRIBE sys_notification")
    print("\n📋 表结构:")
    for row in cursor.fetchall():
        print(f"  {row}")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
