package com.team22.laundry.business;

import com.team22.laundry.data.OrderDAO;
import com.team22.laundry.data.OrderItemDAO;
import com.team22.laundry.data.ServiceDAO;
import com.team22.laundry.model.Order;
import com.team22.laundry.model.ServiceItem;
import com.team22.laundry.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * FR-2: Browse Services and Search Orders by receipt number (order_id).
 */
public class CatalogService {
    private final ServiceDAO serviceDAO;
    private final OrderDAO orderDAO;
    private final OrderItemDAO orderItemDAO;

    public CatalogService(ServiceDAO serviceDAO, OrderDAO orderDAO, OrderItemDAO orderItemDAO) {
        this.serviceDAO = serviceDAO;
        this.orderDAO = orderDAO;
        this.orderItemDAO = orderItemDAO;
    }

    public List<ServiceItem> browseServices() throws SQLException {
        return serviceDAO.findAll();
    }

    public Optional<Order> searchOrderByReceiptNumber(int orderId) throws SQLException {
        Optional<Order> order = orderDAO.findById(orderId);
        if (order.isPresent()) {
            order.get().setItems(orderItemDAO.findByOrderId(orderId));
        }
        return order;
    }

    public Optional<Order> searchOrderByReceiptNumber(User actor, int orderId) throws SQLException, AppException {
        if (actor == null) {
            throw new AppException("يجب تسجيل الدخول أولاً");
        }
        Optional<Order> order = searchOrderByReceiptNumber(orderId);
        if (order.isPresent() && !actor.isAdmin() && order.get().getUserId() != actor.getUserId()) {
            throw new AppException("لا يمكنك استعراض طلب لا يخصك");
        }
        return order;
    }

    public List<Order> getOrdersByUser(User actor) throws SQLException, AppException {
        if (actor == null) {
            throw new AppException("يجب تسجيل الدخول أولاً");
        }
        List<Order> orders = orderDAO.findByUser(actor.getUserId());
        for (Order o : orders) {
            o.setItems(orderItemDAO.findByOrderId(o.getOrderId()));
        }
        return orders;
    }
}
