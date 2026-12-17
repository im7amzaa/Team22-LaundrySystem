package com.team22.laundry.business;

import com.team22.laundry.data.OrderDAO;
import com.team22.laundry.data.OrderItemDAO;
import com.team22.laundry.data.ServiceDAO;
import com.team22.laundry.model.Order;
import com.team22.laundry.model.OrderItem;
import com.team22.laundry.model.ServiceItem;
import com.team22.laundry.model.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * FR-3: Create Order, calculate total, issue receipt (order_id).
 * FR-4: Update order status (Admin) / Cancel order (User, only while Received).
 */
public class OrderService {
    private static final List<String> VALID_STATUSES =
            List.of("Received", "Washing", "Ironing", "Ready", "Delivered", "Cancelled");

    private final OrderDAO orderDAO;
    private final OrderItemDAO orderItemDAO;
    private final ServiceDAO serviceDAO;

    public OrderService(OrderDAO orderDAO, OrderItemDAO orderItemDAO, ServiceDAO serviceDAO) {
        this.orderDAO = orderDAO;
        this.orderItemDAO = orderItemDAO;
        this.serviceDAO = serviceDAO;
    }

    private static double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static class OrderLineRequest {
        public final int serviceId;
        public final int quantity;

        public OrderLineRequest(int serviceId, int quantity) {
            this.serviceId = serviceId;
            this.quantity = quantity;
        }
    }

    public Order createOrder(int userId, List<OrderLineRequest> lines) throws SQLException, AppException {
        if (lines == null || lines.isEmpty()) {
            throw new AppException("يجب إضافة قطعة واحدة على الأقل للطلب");
        }
        if (!orderDAO.userExists(userId)) {
            throw new AppException("المستخدم رقم " + userId + " غير موجود");
        }
        List<ServiceItem> resolvedServices = new ArrayList<>(lines.size());
        for (OrderLineRequest line : lines) {
            if (line == null || line.quantity < 1) {
                int sid = (line == null) ? 0 : line.serviceId;
                throw new AppException("الكمية يجب أن تكون 1 على الأقل (service #" + sid + ")");
            }
            ServiceItem service = serviceDAO.findById(line.serviceId)
                    .orElseThrow(() -> new AppException("الخدمة رقم " + line.serviceId + " غير موجودة"));
            resolvedServices.add(service);
        }

        Connection conn = orderDAO.getConnection();
        boolean previousAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            Order order = new Order(0, userId, null, 0, "Received");
            order = orderDAO.create(order);

            double total = 0;
            for (int i = 0; i < lines.size(); i++) {
                OrderLineRequest line = lines.get(i);
                ServiceItem service = resolvedServices.get(i);
                double subtotal = round2(service.getUnitPrice() * line.quantity);
                OrderItem item = new OrderItem(0, order.getOrderId(), line.serviceId, line.quantity, subtotal);
                orderItemDAO.create(item);
                total = round2(total + subtotal);
            }

            orderDAO.updateTotalAmount(order.getOrderId(), total);
            conn.commit();

            order.setTotalAmount(total);
            order.setItems(orderItemDAO.findByOrderId(order.getOrderId()));
            return order;
        } catch (SQLException | RuntimeException ex) {
            try {
                conn.rollback();
            } catch (SQLException suppressed) {
                ex.addSuppressed(suppressed);
            }
            throw ex;
        } finally {
            conn.setAutoCommit(previousAutoCommit);
        }
    }

    public void updateStatus(User actor, int orderId, String newStatus) throws SQLException, AppException {
        if (actor == null || !actor.isAdmin()) {
            throw new AppException("هذه العملية تتطلب صلاحية Admin");
        }
        if (newStatus == null || !VALID_STATUSES.contains(newStatus)) {
            throw new AppException("حالة غير صالحة: " + newStatus);
        }
        Order existing = orderDAO.findById(orderId)
                .orElseThrow(() -> new AppException("الطلب رقم " + orderId + " غير موجود"));
        if ("Delivered".equals(existing.getStatus()) || "Cancelled".equals(existing.getStatus())) {
            throw new AppException("لا يمكن تعديل حالة طلب مكتمل أو ملغى (" + existing.getStatus() + ")");
        }
        orderDAO.updateStatus(orderId, newStatus);
    }

    public void cancelOrder(User actor, int orderId) throws SQLException, AppException {
        if (actor == null) {
            throw new AppException("يجب تسجيل الدخول أولاً");
        }
        Order order = orderDAO.findById(orderId)
                .orElseThrow(() -> new AppException("الطلب رقم " + orderId + " غير موجود"));

        if (!actor.isAdmin() && order.getUserId() != actor.getUserId()) {
            throw new AppException("لا يمكنك إلغاء طلب لا يخصك");
        }
        if (!"Received".equals(order.getStatus())) {
            throw new AppException("لا يمكن إلغاء الطلب بعد بدء تنفيذه (الحالة الحالية: " + order.getStatus() + ")");
        }
        orderDAO.updateStatus(orderId, "Cancelled");
    }
}
