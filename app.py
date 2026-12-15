from flask import Flask, request, jsonify
from database import init_db
import backend_logic as logic

app = Flask(__name__)
init_db()

@app.route("/api/register", methods=["POST"])
def api_register():
    data = request.json
    res = logic.register_user(
        data.get("full_name"),
        data.get("phone"),
        data.get("username"),
        data.get("password"),
        data.get("role", "Customer")
    )
    return jsonify(res), (201 if res["success"] else 400)

@app.route("/api/login", methods=["POST"])
def api_login():
    data = request.json
    res = logic.login_user(data.get("username"), data.get("password"))
    return jsonify(res), (200 if res["success"] else 401)

@app.route("/api/services", methods=["GET", "POST"])
def api_services():
    if request.method == "GET":
        return jsonify(logic.get_all_services()), 200
    
    data = request.json
    res = logic.add_service(
        data.get("item_name"),
        data.get("service_type"),
        data.get("unit_price"),
        data.get("role")
    )
    return jsonify(res), (201 if res["success"] else 403)

@app.route("/api/services/<int:service_id>", methods=["PUT", "DELETE"])
def api_service_detail(service_id):
    data = request.json or {}
    if request.method == "PUT":
        res = logic.update_service(
            service_id,
            data.get("item_name"),
            data.get("service_type"),
            data.get("unit_price"),
            data.get("role")
        )
        return jsonify(res), (200 if res["success"] else 400)
    
    res = logic.delete_service(service_id, data.get("role"))
    return jsonify(res), (200 if res["success"] else 400)

@app.route("/api/orders", methods=["GET", "POST"])
def api_orders():
    if request.method == "GET":
        user_id = request.args.get("user_id", type=int)
        order_id = request.args.get("order_id", type=int)
        return jsonify(logic.get_orders(user_id=user_id, order_id=order_id)), 200

    data = request.json
    res = logic.create_order(data.get("user_id"), data.get("items", []))
    return jsonify(res), (201 if res["success"] else 400)

@app.route("/api/orders/<int:order_id>/status", methods=["PUT"])
def api_update_status(order_id):
    data = request.json
    res = logic.update_order_status(order_id, data.get("status"), data.get("role"))
    return jsonify(res), (200 if res["success"] else 403)

@app.route("/api/orders/<int:order_id>/cancel", methods=["PUT"])
def api_cancel_order(order_id):
    data = request.json
    res = logic.cancel_order(order_id, data.get("user_id"), data.get("role"))
    return jsonify(res), (200 if res["success"] else 400)

@app.route("/api/reports/revenue", methods=["GET"])
def api_revenue():
    role = request.args.get("role")
    res = logic.get_revenue_report(role)
    return jsonify(res), (200 if res["success"] else 403)

if __name__ == "__main__":
    app.run(debug=True, port=5000)
