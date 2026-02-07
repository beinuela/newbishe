import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    
    # Correct BCrypt hash for "123456"
    pwd_hash = "$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG"
    
    query = "UPDATE sys_user SET password_hash = %s WHERE status = 1"
    cursor.execute(query, (pwd_hash,))
    
    conn.commit()
    print(f"Successfully updated {cursor.rowcount} users.")
    
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
