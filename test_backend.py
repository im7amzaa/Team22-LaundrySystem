import unittest
import os
import database
import backend_logic as logic

class TestLaundryBackend(unittest.TestCase):

    @classmethod
    def setUpClass(cls):
        database.DB_NAME = "test_laundry.db"
        if os.path.exists("test_laundry.db"):
            os.remove("test_laundry.db")
        database.init_db()

    @classmethod
    def tearDownClass(cls):
        if os.path.exists("test_laundry.db"):
            os.remove("test_laundry.db")

    def test_01_register_and_login(self):
        reg = logic.register_user("Abdullah Dawood", "0791234567", "abdullah", "pass123", "Customer")
        self.assertTrue(reg["success"])

        login_ok = logic.login_user("abdullah", "pass123")
        self.assertTrue(login_ok["success"])
        self.assertEqual(login_ok["user"]["role"], "Customer")

        login_fail = logic.login_user("abdullah", "wrongpass")
        self.assertFalse(login_fail["success"])

    def test_02_services_crud_and_permissions(self):
        unauth = logic.add_service("Jacket", "Dry Clean", 2.5, "Customer")
        self.assertFalse(unauth["success"])

        added = logic.add_service("Jacket", "Dry Clean", 2.5, "Admin")
        self.assertTrue(added["success"])
        s_id = added["service_id"]

        updated = logic.update_service(s_id, "Winter Jacket", "Dry Clean", 3.0, "Admin")
        self.assertTrue(updated["success"])

        deleted = logic.delete_service(s_id, "Admin")
        self.assertTrue(deleted["success"])

    def test_03_create_order_and_calculate_total(self):
        items = [
            {"service_id": 1, "quantity": 2},
            {"service_id": 2, "quantity": 3}
        ]
        res = logic.create_order(user_id=2, items_list=items)
        self.assertTrue(res["success"])
        self.assertEqual(res["receipt"]["total_amount"], 6.00)

    def test_04_update_and_cancel_order(self):
        order_res = logic.create_order(user_id=2, items_list=[{"service_id": 1, "quantity": 1}])
        order_id = order_res["receipt"]["order_id"]

        cancel_ok = logic.cancel_order(order_id, user_id=2, user_role="Customer")
        self.assertTrue(cancel_ok["success"])

        order_res2 = logic.create_order(user_id=2, items_list=[{"service_id": 1, "quantity": 1}])
        order_id2 = order_res2["receipt"]["order_id"]

        logic.update_order_status(order_id2, "In Progress", "Admin")
        cancel_fail = logic.cancel_order(order_id2, user_id=2, user_role="Customer")
        self.assertFalse(cancel_fail["success"])

    def test_05_revenue_report(self):
        report = logic.get_revenue_report("Admin")
        self.assertTrue(report["success"])
        self.assertGreaterEqual(report["report"]["total_revenue"], 6.00)

if __name__ == "__main__":
    unittest.main(verbosity=2)
