import mysql.connector

def run_sql_file(filename, auth):
    try:
        conn = mysql.connector.connect(**auth)
        cursor = conn.cursor()
        
        with open(filename, 'r', encoding='utf-8') as f:
            sql_full = f.read()
            
        # Split by semicolon and filter empty statements
        # Note: This simple splitter might fail on procedures or strings with semicolons
        # but for this script it should be fine.
        statements = sql_full.split(';')
        
        for statement in statements:
            stmt = statement.strip()
            if stmt:
                cursor.execute(stmt)
            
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

run_sql_file(r"d:\Antigravity\newbishe\sql\fix-v4.sql", auth)
