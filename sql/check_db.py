import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    cursor.execute("SELECT id, username, status, password_hash FROM sys_user")
    rows = cursor.fetchall()
    for row in rows:
        print(row)
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
