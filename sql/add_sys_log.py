import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # Create sys_log table
    create_table_sql = """
    CREATE TABLE IF NOT EXISTS sys_log (
        id          BIGINT PRIMARY KEY AUTO_INCREMENT,
        user_id     BIGINT,
        username    VARCHAR(64),
        operation   VARCHAR(128) NOT NULL COMMENT '操作名称',
        method      VARCHAR(255) COMMENT '请求方法',
        params      TEXT COMMENT '请求参数',
        time        BIGINT COMMENT '执行时长(毫秒)',
        ip          VARCHAR(64) COMMENT 'IP地址',
        created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    ) ENGINE=InnoDB COMMENT='系统操作日志表';
    """
    cursor.execute(create_table_sql)
    
    # Add index
    cursor.execute("CREATE INDEX idx_log_user ON sys_log(user_id)")
    cursor.execute("CREATE INDEX idx_log_time ON sys_log(created_at)")
    
    conn.commit()
    print("sys_log table and indexes created successfully.")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
