package com.team22.laundry.ui;

import com.team22.laundry.business.AdminService;
import com.team22.laundry.business.AuthService;
import com.team22.laundry.business.CatalogService;
import com.team22.laundry.business.OrderService;
import com.team22.laundry.data.DatabaseManager;
import com.team22.laundry.data.OrderDAO;
import com.team22.laundry.data.OrderItemDAO;
import com.team22.laundry.data.ServiceDAO;
import com.team22.laundry.data.UserDAO;
import com.team22.laundry.model.ServiceItem;
import com.team22.laundry.model.User;

import javax.swing.*;
import java.sql.Connection;

/**
 * Swing entry point (Presentation Tier). Reuses the exact same business/data
 * layers as Main.java (console) -- no business logic lives in this package.
 */
public class GuiMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Connection conn = DatabaseManager.connect("jdbc:sqlite:laundry.db");
                DatabaseManager.initializeSchema(conn);

                UserDAO userDAO = new UserDAO(conn);
                ServiceDAO serviceDAO = new ServiceDAO(conn);
                OrderDAO orderDAO = new OrderDAO(conn);
                OrderItemDAO orderItemDAO = new OrderItemDAO(conn);
                seedDemoData(userDAO, serviceDAO);

                AppContext ctx = new AppContext(
                        new AuthService(userDAO),
                        new CatalogService(serviceDAO, orderDAO, orderItemDAO),
                        new OrderService(orderDAO, orderItemDAO, serviceDAO),
                        new AdminService(serviceDAO, orderDAO));

                new LoginFrame(ctx).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "تعذر بدء التطبيق: " + e.getMessage(),
                        "خطأ", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }

    private static void seedDemoData(UserDAO userDAO, ServiceDAO serviceDAO) throws Exception {
        if (userDAO.findAll().isEmpty()) {
            userDAO.create(new User(0, "Admin User", "0790000000", "admin", "admin123", "Admin"));
            userDAO.create(new User(0, "Khalil Qudaimi", "0791234567", "user1", "user123", "User"));
        }
        if (serviceDAO.findAll().isEmpty()) {
            serviceDAO.create(new ServiceItem(0, "قميص", "غسيل", 1.50));
            serviceDAO.create(new ServiceItem(0, "بنطال", "غسيل", 2.00));
            serviceDAO.create(new ServiceItem(0, "قميص", "كي", 1.00));
            serviceDAO.create(new ServiceItem(0, "بدلة", "تنظيف جاف", 6.00));
        }
    }
}
