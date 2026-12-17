package com.team22.laundry;

import com.team22.laundry.business.*;
import com.team22.laundry.data.*;
import com.team22.laundry.model.*;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Minimal Console presentation layer used to exercise the Business Logic / Data tiers
 * for this stage. The Frontend teammate can later build a GUI on top of the same
 * business package (AuthService / CatalogService / OrderService / AdminService)
 * without touching this stage's code.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private static AuthService authService;
    private static CatalogService catalogService;
    private static OrderService orderService;
    private static AdminService adminService;
    private static User currentUser;

    public static void main(String[] args) throws Exception {
        // Force UTF-8 output regardless of the OS default locale/codepage so Arabic
        // text renders correctly. On Windows cmd, also run `chcp 65001` first (see README).
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        Connection conn = DatabaseManager.connect("jdbc:sqlite:laundry.db");
        DatabaseManager.initializeSchema(conn);

        UserDAO userDAO = new UserDAO(conn);
        ServiceDAO serviceDAO = new ServiceDAO(conn);
        OrderDAO orderDAO = new OrderDAO(conn);
        OrderItemDAO orderItemDAO = new OrderItemDAO(conn);

        seedDemoData(userDAO, serviceDAO);

        authService = new AuthService(userDAO);
        catalogService = new CatalogService(serviceDAO, orderDAO, orderItemDAO);
        orderService = new OrderService(orderDAO, orderItemDAO, serviceDAO);
        adminService = new AdminService(serviceDAO, orderDAO);

        System.out.println("=== نظام إدارة وتتبع طلبات الغسيل (Team 22) ===");

        while (true) {
            if (currentUser == null) {
                if (!loginMenu()) break;
            } else if (currentUser.isAdmin()) {
                adminMenu();
            } else {
                userMenu();
            }
        }

        conn.close();
        System.out.println("تم إنهاء البرنامج.");
    }

    private static void seedDemoData(UserDAO userDAO, ServiceDAO serviceDAO) throws SQLException {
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

    private static boolean loginMenu() {
        System.out.println("\n1) تسجيل الدخول\n0) خروج");
        System.out.print("اختر: ");
        String choice = scanner.nextLine().trim();
        if (choice.equals("0")) return false;

        System.out.print("اسم المستخدم: ");
        String username = scanner.nextLine().trim();
        System.out.print("كلمة المرور: ");
        String password = scanner.nextLine().trim();

        try {
            AuthService.LoginResult result = authService.login(username, password);
            if (result.isOk()) {
                currentUser = result.getUser();
                System.out.println("مرحباً " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
            } else {
                System.out.println("خطأ: " + result.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("خطأ في النظام: " + e.getMessage());
        }
        return true;
    }

    private static void userMenu() {
        System.out.println("\n--- قائمة المستخدم (" + currentUser.getFullName() + ") ---");
        System.out.println("1) استعراض الخدمات");
        System.out.println("2) إنشاء طلب جديد");
        System.out.println("3) البحث عن طلب برقم الوصل");
        System.out.println("4) إلغاء طلب");
        System.out.println("5) تسجيل الخروج");
        System.out.print("اختر: ");
        String choice = scanner.nextLine().trim();

        try {
            switch (choice) {
                case "1" -> browseServices();
                case "2" -> createOrderFlow();
                case "3" -> searchOrderFlow();
                case "4" -> cancelOrderFlow();
                case "5" -> currentUser = null;
                default -> System.out.println("اختيار غير صحيح");
            }
        } catch (Exception e) {
            System.out.println("خطأ: " + e.getMessage());
        }
    }

    private static void adminMenu() {
        System.out.println("\n--- قائمة المدير (" + currentUser.getFullName() + ") ---");
        System.out.println("1) استعراض الخدمات");
        System.out.println("2) البحث عن طلب برقم الوصل");
        System.out.println("3) تحديث حالة طلب");
        System.out.println("4) إضافة خدمة جديدة");
        System.out.println("5) تعديل سعر خدمة");
        System.out.println("6) حذف خدمة");
        System.out.println("7) عرض تقرير الإيرادات");
        System.out.println("8) تسجيل الخروج");
        System.out.print("اختر: ");
        String choice = scanner.nextLine().trim();

        try {
            switch (choice) {
                case "1" -> browseServices();
                case "2" -> searchOrderFlow();
                case "3" -> updateStatusFlow();
                case "4" -> addServiceFlow();
                case "5" -> updatePriceFlow();
                case "6" -> deleteServiceFlow();
                case "7" -> revenueReportFlow();
                case "8" -> currentUser = null;
                default -> System.out.println("اختيار غير صحيح");
            }
        } catch (Exception e) {
            System.out.println("خطأ: " + e.getMessage());
        }
    }

    private static void browseServices() throws SQLException {
        List<ServiceItem> services = catalogService.browseServices();
        System.out.println("قائمة الخدمات:");
        for (ServiceItem s : services) System.out.println("  " + s);
    }

    private static void searchOrderFlow() throws SQLException {
        System.out.print("أدخل رقم الوصل: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());
        Optional<Order> found = catalogService.searchOrderByReceiptNumber(orderId);
        if (found.isEmpty()) {
            System.out.println("الطلب غير موجود");
            return;
        }
        Order order = found.get();
        System.out.println(order);
        for (OrderItem item : order.getItems()) System.out.println(item);
    }

    private static void createOrderFlow() throws SQLException {
        List<ServiceItem> services = catalogService.browseServices();
        System.out.println("الخدمات المتاحة:");
        for (ServiceItem s : services) System.out.println("  " + s);

        List<OrderService.OrderLineRequest> lines = new ArrayList<>();
        while (true) {
            System.out.print("رقم الخدمة (0 لإنهاء الإضافة): ");
            int serviceId = Integer.parseInt(scanner.nextLine().trim());
            if (serviceId == 0) break;
            System.out.print("الكمية: ");
            int qty = Integer.parseInt(scanner.nextLine().trim());
            lines.add(new OrderService.OrderLineRequest(serviceId, qty));
        }

        try {
            Order order = orderService.createOrder(currentUser.getUserId(), lines);
            System.out.println("تم إنشاء الطلب بنجاح: " + order);
        } catch (AppException e) {
            System.out.println("تعذر إنشاء الطلب: " + e.getMessage());
        }
    }

    private static void cancelOrderFlow() throws SQLException {
        System.out.print("أدخل رقم الوصل المراد إلغاؤه: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());
        try {
            orderService.cancelOrder(currentUser, orderId);
            System.out.println("تم إلغاء الطلب بنجاح");
        } catch (AppException e) {
            System.out.println("تعذر الإلغاء: " + e.getMessage());
        }
    }

    private static void updateStatusFlow() throws SQLException {
        System.out.print("رقم الوصل: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("الحالة الجديدة (Received/Washing/Ironing/Ready/Delivered/Cancelled): ");
        String status = scanner.nextLine().trim();
        try {
            orderService.updateStatus(currentUser, orderId, status);
            System.out.println("تم تحديث الحالة بنجاح");
        } catch (AppException e) {
            System.out.println("تعذر التحديث: " + e.getMessage());
        }
    }

    private static void addServiceFlow() throws SQLException {
        System.out.print("اسم القطعة: ");
        String name = scanner.nextLine().trim();
        System.out.print("نوع الخدمة: ");
        String type = scanner.nextLine().trim();
        System.out.print("السعر: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        try {
            ServiceItem s = adminService.addService(currentUser, name, type, price);
            System.out.println("تمت الإضافة: " + s);
        } catch (AppException e) {
            System.out.println("تعذرت الإضافة: " + e.getMessage());
        }
    }

    private static void updatePriceFlow() throws SQLException {
        System.out.print("رقم الخدمة: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("السعر الجديد: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        try {
            adminService.updateServicePrice(currentUser, id, price);
            System.out.println("تم تحديث السعر");
        } catch (AppException e) {
            System.out.println("تعذر التحديث: " + e.getMessage());
        }
    }

    private static void deleteServiceFlow() throws SQLException {
        System.out.print("رقم الخدمة المراد حذفها: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        try {
            adminService.deleteService(currentUser, id);
            System.out.println("تم الحذف");
        } catch (AppException e) {
            System.out.println("تعذر الحذف: " + e.getMessage());
        }
    }

    private static void revenueReportFlow() {
        try {
            AdminService.RevenueReport report = adminService.getRevenueReport(currentUser);
            System.out.println(report);
        } catch (Exception e) {
            System.out.println("تعذر عرض التقرير: " + e.getMessage());
        }
    }
}
