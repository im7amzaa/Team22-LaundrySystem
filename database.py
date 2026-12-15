import sqlite3

DB_NAME = "laundry.db"

def get_connection():
    conn = sqlite3.connect(DB_NAME)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON;")
    return conn

def init_db():
    conn = get_connection()
    cursor = conn.cursor()

    cursor.execute("""
    CREATE TABLE IF NOT EXISTS Users (
        user_id INTEGER PRIMARY KEY AUTOINCREMENT,
        full_name TEXT NOT NULL,
        phone TEXT NOT NULL,
        username TEXT UNIQUE NOT NULL,
        password TEXT NOT NULL,
        role TEXT NOT NULL CHECK(role IN ('Customer', 'Admin'))
    );
    """)

    cursor.execute("""
    CREATE TABLE IF NOT EXISTS Services (
        service_id INTEGER PRIMARY KEY AUTOINCREMENT,
        item_name TEXT NOT NULL,
        service_type TEXT NOT NULL,
        unit_price REAL NOT NULL
    );
    """)

    cursor.execute("""
    CREATE TABLE IF NOT EXISTS Orders (
        order_id INTEGER PRIMARY KEY AUTOINCREMENT,
        user_id INTEGER NOT NULL,
        order_date TEXT NOT NULL,
        total_amount REAL NOT NULL,
        status TEXT NOT NULL DEFAULT 'Pending',
        FOREIGN KEY (user_id) REFERENCES Users(user_id)
    );
    """)

    cursor.execute("""
    CREATE TABLE IF NOT EXISTS Orders_items (
        detail_id INTEGER PRIMARY KEY AUTOINCREMENT,
        order_id INTEGER NOT NULL,
        service_id INTEGER NOT NULL,
        quantity INTEGER NOT NULL,
        subtotal REAL NOT NULL,
        FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE,
        FOREIGN KEY (service_id) REFERENCES Services(service_id)
    );
    """)

    cursor.execute("SELECT COUNT(*) FROM Users")
    if cursor.fetchone()[0] == 0:
        cursor.execute("""
            INSERT INTO Users (full_name, phone, username, password, role)
            VALUES ('System Admin', '0790000000', 'admin', 'admin123', 'Admin')
        """)
        cursor.execute("""
            INSERT INTO Users (full_name, phone, username, password, role)
            VALUES ('Ahmad Ali', '0781111111', 'ahmad', '1234', 'Customer')
        """)

    cursor.execute("SELECT COUNT(*) FROM Services")
    if cursor.fetchone()[0] == 0:
        sample_services = [
            ('Thobe / Dishdasha', 'Wash & Iron', 1.50),
            ('Shirt', 'Dry Clean', 1.00),
            ('Suit (2 Pieces)', 'Dry Clean', 3.50),
            ('Blanket', 'Wash Only', 4.00)
        ]
        cursor.executemany("""
            INSERT INTO Services (item_name, service_type, unit_price)
            VALUES (?, ?, ?)
        """, sample_services)

    conn.commit()
    conn.close()

if __name__ == "__main__":
    init_db()
    print("Database initialized successfully!")
