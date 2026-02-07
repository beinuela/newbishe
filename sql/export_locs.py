import mysql.connector
import json

def decimal_default(obj):
    return float(obj)

try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Lyk20041102.",
        database="emergency_supply"
    )
    cursor = conn.cursor(dictionary=True)
    cursor.execute("SELECT id, name, latitude, longitude FROM location")
    rows = cursor.fetchall()
    
    # Clean up Decimal objects
    for row in rows:
        row['latitude'] = float(row['latitude'])
        row['longitude'] = float(row['longitude'])
        
    with open('locations_export.json', 'w', encoding='utf-8') as f:
        json.dump(rows, f, ensure_ascii=False, indent=2)
    
    print("Exported to locations_export.json")
    cursor.close()
    conn.close()
except Exception as e:
    print(f"Error: {e}")
