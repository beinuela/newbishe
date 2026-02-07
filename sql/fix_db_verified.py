import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # Verified BCrypt hash for "123456" from the backend itself
    pwd_hash = "$2a$10$PvfBTB57uXWvKHXu/xFepeWCz1mbqBPq1IqT0eF/LAx.tz70I2Ram"
    
    query = "UPDATE sys_user SET password_hash = %s WHERE status = 1"
    cursor.execute(query, (pwd_hash,))
    
    conn.commit()
    print(f"Successfully updated {cursor.rowcount} users with verified hash.")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
