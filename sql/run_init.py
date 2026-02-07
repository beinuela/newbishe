import mysql.connector

def run_sql_file(filename, auth):
    try:
        conn = mysql.connector.connect(**auth)
        cursor = conn.cursor()
        
        with open(filename, 'r', encoding='utf-8') as f:
            sql = f.read()
            
        # Split by semicolon, but be careful with multi-line statements
        # For simplicity, we can use the 'multi=True' flag in execute
        for result in cursor.execute(sql, multi=True):
            pass # Exhaust the generator
            
        conn.commit()
        print("SQL script executed successfully.")
        cursor.close()
        conn.close()
    except Exception as e:
        print(f"Error: {e}")

auth = {
    "host": "localhost",
    "user": "root",
    "password": "Lyk20041102.",
    "database": "emergency_supply"
}

run_sql_file(r"d:\Antigravity\newbishe\sql\full-project-init.sql", auth)
