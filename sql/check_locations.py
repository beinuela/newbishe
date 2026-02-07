import mysql.connector

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor()
    cursor.execute("SELECT id, name, type, address, latitude, longitude FROM location ORDER BY id")
    rows = cursor.fetchall()
    print("ID | Name | Type | Address | Latitude | Longitude")
    print("-" * 80)
    for row in rows:
        print(f"{row[0]} | {row[1]} | {row[2]} | {row[3]} | {row[4]} | {row[5]}")
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
