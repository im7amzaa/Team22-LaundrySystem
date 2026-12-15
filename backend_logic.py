from datetime import datetime
from database import get_connection

# FR-1: Authentication & Role Validation
def register_user(full_name, phone, username, password, role="Customer"):
    conn = get_connection()
    try:
        cursor = conn.cursor()
        cursor.execute("""
            INSERT INTO Users (full_name, phone, username, password, role)
            VALUES (?, ?, ?, ?, ?)
        """, (full_name, phone, username, password, role))
        conn.commit()
        return {"success": True, "user_id": cursor.lastrowid, "message": "User registered successfully"}
    except Exception as e:
        return {"success": False, "message": f"Registration failed: {str(e)}"}
    finally:
        conn.close()

def login_user(username, password):
    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("""
        SELECT user_id, full_name, phone, username, role
        FROM Users
        WHERE username = ? AND password = ?
    """, (username, password))
    user = cursor.fetchone()
    conn.close()

    if user:
        return {"success": True, "user": dict(user)}
    return {"success": False, "message": "Invalid username or password"}

# FR-2: Browse Services & Search Orders
def get_all_services():
    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("SELECT * FROM Services")
    services = [dict(row) for row in cursor.fetchall()]
    conn.close()
    return services

def get_orders(user_id=None, order_id=None):
    conn = get_connection()
    cursor = conn.cursor()

    if order_id:
        cursor.execute("SELECT * FROM Orders WHERE order_id = ?", (order_id,))
        order = cursor.fetchone()
        if not order:
            conn.close()
            return []
        order_dict = dict(order)
        cursor.execute("""
            SELECT oi.detail_id, s.item_name, s.service_type, s.unit_price, oi.quantity, oi.subtotal
            FROM Orders_items oi
            JOIN Services s ON oi.service_id = s.service_id
            WHERE oi.order_id = ?
        """, (order_id,))
        order_dict["items"] = [dict(item) for item in cursor.fetchall()]
        conn.close()
        return [order_dict]

    elif user_id:
        cursor.execute("SELECT * FROM Orders WHERE user_id = ? ORDER BY order_id DESC", (user_id,))
    else:
        cursor.execute("SELECT * FROM Orders ORDER BY order_id DESC")

    orders = [dict(row) for row in cursor.fetchall()]
    conn.close()
    return orders

# FR-3: Create Orders, Calculate Total & Receipt
def create_order(user_id, items_list):
    if not items_list:
        return {"success": False, "message": "Order must contain at least one item"}

    conn = get_connection()
    cursor = conn.cursor()

    try:
        total_amount = 0.0
        prepared_items = []

        for item in items_list:
            cursor.execute("SELECT item_name, service_type, unit_price FROM Services WHERE service_id = ?", (item["service_id"],))
            service = cursor.fetchone()
            if not service:
                conn.close()
                return {"success": False, "message": f"Service ID {item['service_id']} not found"}

            qty = int(item["quantity"])
            if qty <= 0:
                conn.close()
                return {"success": False, "message": "Quantity must be greater than zero"}

            subtotal = round(service["unit_price"] * qty, 2)
            total_amount += subtotal
            prepared_items.append({
                "service_id": item["service_id"],
                "item_name": service["item_name"],
                "service_type": service["service_type"],
                "unit_price": service["unit_price"],
                "quantity": qty,
                "subtotal": subtotal
            })

        total_amount = round(total_amount, 2)
        order_date = datetime.now().strftime("%Y-%m-%d %H:%M:%S")

        cursor.execute("""
            INSERT INTO Orders (user_id, order_date, total_amount, status)
            VALUES (?, ?, ?, 'Pending')
        """, (user_id, order_date, total_amount))
        order_id = cursor.lastrowid

        for p_item in prepared_items:
            cursor.execute("""
                INSERT INTO Orders_items (order_id, service_id, quantity, subtotal)
                VALUES (?, ?, ?, ?)
            """, (order_id, p_item["service_id"], p_item["quantity"], p_item["subtotal"]))

        conn.commit()

        receipt = {
            "order_id": order_id,
            "user_id": user_id,
            "order_date": order_date,
            "status": "Pending",
            "items": prepared_items,
            "total_amount": total_amount
        }
        return {"success": True, "receipt": receipt}

    except Exception as e:
        conn.rollback()
        return {"success": False, "message": str(e)}
    finally:
        conn.close()

# FR-4: Update Order Status & Cancel Orders
def update_order_status(order_id, new_status, user_role):
    if user_role != "Admin":
        return {"success": False, "message": "Unauthorized: Only Admin can update order status"}

    allowed_statuses = ["Pending", "In Progress", "Ready", "Completed", "Cancelled"]
    if new_status not in allowed_statuses:
        return {"success": False, "message": "Invalid status value"}

    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("UPDATE Orders SET status = ? WHERE order_id = ?", (new_status, order_id))
    updated = cursor.rowcount
    conn.commit()
    conn.close()

    if updated:
        return {"success": True, "message": f"Order #{order_id} updated to {new_status}"}
    return {"success": False, "message": "Order not found"}

def cancel_order(order_id, user_id, user_role):
    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("SELECT user_id, status FROM Orders WHERE order_id = ?", (order_id,))
    order = cursor.fetchone()

    if not order:
        conn.close()
        return {"success": False, "message": "Order not found"}

    if user_role == "Customer":
        if order["user_id"] != user_id:
            conn.close()
            return {"success": False, "message": "Unauthorized: You can only cancel your own orders"}
        if order["status"] != "Pending":
            conn.close()
            return {"success": False, "message": "Cannot cancel order after processing has started"}

    cursor.execute("UPDATE Orders SET status = 'Cancelled' WHERE order_id = ?", (order_id,))
    conn.commit()
    conn.close()
    return {"success": True, "message": f"Order #{order_id} has been cancelled"}

# FR-5: Manage Services & View Revenue Reports
def add_service(item_name, service_type, unit_price, user_role):
    if user_role != "Admin":
        return {"success": False, "message": "Unauthorized: Admin access required"}

    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("""
        INSERT INTO Services (item_name, service_type, unit_price)
        VALUES (?, ?, ?)
    """, (item_name, service_type, float(unit_price)))
    conn.commit()
    new_id = cursor.lastrowid
    conn.close()
    return {"success": True, "service_id": new_id, "message": "Service added successfully"}

def update_service(service_id, item_name, service_type, unit_price, user_role):
    if user_role != "Admin":
        return {"success": False, "message": "Unauthorized: Admin access required"}

    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("""
        UPDATE Services
        SET item_name = ?, service_type = ?, unit_price = ?
        WHERE service_id = ?
    """, (item_name, service_type, float(unit_price), service_id))
    updated = cursor.rowcount
    conn.commit()
    conn.close()

    if updated:
        return {"success": True, "message": "Service updated successfully"}
    return {"success": False, "message": "Service not found"}

def delete_service(service_id, user_role):
    if user_role != "Admin":
        return {"success": False, "message": "Unauthorized: Admin access required"}

    conn = get_connection()
    cursor = conn.cursor()
    try:
        cursor.execute("DELETE FROM Services WHERE service_id = ?", (service_id,))
        deleted = cursor.rowcount
        conn.commit()
        if deleted:
            return {"success": True, "message": "Service deleted successfully"}
        return {"success": False, "message": "Service not found"}
    except Exception as e:
        return {"success": False, "message": "Cannot delete service linked to existing orders"}
    finally:
        conn.close()

def get_revenue_report(user_role):
    if user_role != "Admin":
        return {"success": False, "message": "Unauthorized: Admin access required"}

    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("""
        SELECT 
            COUNT(*) as total_orders,
            COALESCE(SUM(CASE WHEN status != 'Cancelled' THEN total_amount ELSE 0 END), 0) as total_revenue,
            COALESCE(SUM(CASE WHEN status = 'Completed' THEN total_amount ELSE 0 END), 0) as completed_revenue
        FROM Orders
    """)
    stats = dict(cursor.fetchone())
    conn.close()
    return {"success": True, "report": stats}
