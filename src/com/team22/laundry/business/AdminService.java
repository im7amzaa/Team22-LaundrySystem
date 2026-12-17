package com.team22.laundry.business;

import com.team22.laundry.data.OrderDAO;
import com.team22.laundry.data.ServiceDAO;
import com.team22.laundry.model.Order;
import com.team22.laundry.model.ServiceItem;
import com.team22.laundry.model.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

/**
 * FR-5: Manage Services & Prices, View Reports & Revenue. Admin-only (NFR-3, RBAC).
 */
public class AdminService {
    private final ServiceDAO serviceDAO;
    private final OrderDAO orderDAO;

    public AdminService(ServiceDAO serviceDAO, OrderDAO orderDAO) {
        this.serviceDAO = serviceDAO;
        this.orderDAO = orderDAO;
    }

    private static double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private void requireAdmin(User actor) throws AppException {
        if (actor == null || !actor.isAdmin()) {
            throw new AppException("هذه العملية تتطلب صلاحية Admin");
        }
    }

    public ServiceItem addService(User actor, String itemName, String serviceType, double unitPrice)
            throws SQLException, AppException {
        requireAdmin(actor);
        if (itemName == null || itemName.trim().isEmpty()) {
            throw new AppException("اسم القطعة مطلوب");
        }
        if (unitPrice < 0) throw new AppException("السعر لا يمكن أن يكون سالباً");
        String cleanType = (serviceType == null) ? "" : serviceType.trim();
        return serviceDAO.create(new ServiceItem(0, itemName.trim(), cleanType, round2(unitPrice)));
    }

    public void updateServicePrice(User actor, int serviceId, double newPrice) throws SQLException, AppException {
        requireAdmin(actor);
        if (newPrice < 0) throw new AppException("السعر لا يمكن أن يكون سالباً");
        ServiceItem s = serviceDAO.findById(serviceId)
                .orElseThrow(() -> new AppException("الخدمة غير موجودة"));
        s.setUnitPrice(round2(newPrice));
        serviceDAO.update(s);
    }

    public void updateService(User actor, int serviceId, String itemName, String serviceType, double unitPrice)
            throws SQLException, AppException {
        requireAdmin(actor);
        if (itemName == null || itemName.trim().isEmpty()) {
            throw new AppException("اسم القطعة مطلوب");
        }
        if (unitPrice < 0) throw new AppException("السعر لا يمكن أن يكون سالباً");
        ServiceItem s = serviceDAO.findById(serviceId)
                .orElseThrow(() -> new AppException("الخدمة غير موجودة"));
        s.setItemName(itemName.trim());
        s.setServiceType(serviceType == null ? "" : serviceType.trim());
        s.setUnitPrice(round2(unitPrice));
        serviceDAO.update(s);
    }

    public void deleteService(User actor, int serviceId) throws SQLException, AppException {
        requireAdmin(actor);
        serviceDAO.findById(serviceId)
                .orElseThrow(() -> new AppException("الخدمة غير موجودة"));
        try {
            if (!serviceDAO.delete(serviceId)) {
                throw new AppException("الخدمة غير موجودة");
            }
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toUpperCase().contains("FOREIGN KEY")) {
                throw new AppException("لا يمكن حذف خدمة مرتبطة بطلبات حالية");
            }
            throw e;
        }
    }

    public static class RevenueReport {
        public int totalOrders;
        public int completedOrders;
        public int inProgressOrders;
        public int cancelledOrders;
        public double totalRevenue; // sum of total_amount for non-cancelled orders

        @Override
        public String toString() {
            return "إجمالي الطلبات: " + totalOrders
                    + " | مكتملة (Delivered): " + completedOrders
                    + " | قيد التنفيذ: " + inProgressOrders
                    + " | ملغاة: " + cancelledOrders
                    + " | إجمالي الإيرادات: " + String.format("%.2f", totalRevenue);
        }
    }

    public RevenueReport getRevenueReport(User actor) throws SQLException, AppException {
        requireAdmin(actor);
        List<Order> all = orderDAO.findAll();
        RevenueReport report = new RevenueReport();
        for (Order o : all) {
            report.totalOrders++;
            switch (o.getStatus()) {
                case "Delivered":
                    report.completedOrders++;
                    break;
                case "Cancelled":
                    report.cancelledOrders++;
                    break;
                default:
                    report.inProgressOrders++;
                    break;
            }
            if (!"Cancelled".equals(o.getStatus())) {
                report.totalRevenue = round2(report.totalRevenue + o.getTotalAmount());
            }
        }
        return report;
    }
}
