package com.team22.laundry;

import com.team22.laundry.business.AppException;
import com.team22.laundry.business.OrderService;
import com.team22.laundry.data.*;
import com.team22.laundry.model.*;
import org.junit.Before;
import org.junit.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.Assert.*;

/** Covers TC-07 to TC-11 (FR-3: Create Order, FR-4: Update/Cancel Order). */
public class OrderServiceTest {
    private OrderService orderService;
    private OrderDAO orderDAO;
    private User admin;
    private User normalUser;
    private int shirtServiceId;

    @Before
    public void setUp() throws Exception {
        Connection conn = DatabaseManager.connect("jdbc:sqlite::memory:");
        DatabaseManager.initializeSchema(conn);
        ServiceDAO serviceDAO = new ServiceDAO(conn);
        orderDAO = new OrderDAO(conn);
        OrderItemDAO orderItemDAO = new OrderItemDAO(conn);
        UserDAO userDAO = new UserDAO(conn);

        orderService = new OrderService(orderDAO, orderItemDAO, serviceDAO);

        ServiceItem shirt = serviceDAO.create(new ServiceItem(0, "Shirt", "Wash", 1.5));
        shirtServiceId = shirt.getServiceId();

        admin = userDAO.create(new User(0, "Admin", "077", "admin", "pass", "Admin"));
        normalUser = userDAO.create(new User(0, "User", "079", "user1", "pass", "User"));
    }

    @Test
    public void TC07_createOrderWithValidQuantity_calculatesTotalAutomatically() throws Exception {
        List<OrderService.OrderLineRequest> lines =
                List.of(new OrderService.OrderLineRequest(shirtServiceId, 3));
        Order order = orderService.createOrder(normalUser.getUserId(), lines);
        assertEquals(4.5, order.getTotalAmount(), 0.001);
        assertEquals(1, order.getItems().size());
    }

    @Test(expected = AppException.class)
    public void TC08_createOrderWithZeroQuantity_isRejected() throws Exception {
        List<OrderService.OrderLineRequest> lines =
                List.of(new OrderService.OrderLineRequest(shirtServiceId, 0));
        orderService.createOrder(normalUser.getUserId(), lines);
    }

    @Test
    public void TC09_adminUpdatesOrderStatus_updatesImmediately() throws Exception {
        Order order = orderDAO.create(new Order(0, normalUser.getUserId(), null, 1.5, "Received"));
        orderService.updateStatus(admin, order.getOrderId(), "Washing");
        Order updated = orderDAO.findById(order.getOrderId()).get();
        assertEquals("Washing", updated.getStatus());
    }

    @Test
    public void TC10_userCancelsReceivedOrder_succeeds() throws Exception {
        Order order = orderDAO.create(new Order(0, normalUser.getUserId(), null, 1.5, "Received"));
        orderService.cancelOrder(normalUser, order.getOrderId());
        Order updated = orderDAO.findById(order.getOrderId()).get();
        assertEquals("Cancelled", updated.getStatus());
    }

    @Test(expected = AppException.class)
    public void TC11_userCancelsOrderAfterWashingStarted_isRejected() throws Exception {
        Order order = orderDAO.create(new Order(0, normalUser.getUserId(), null, 1.5, "Washing"));
        orderService.cancelOrder(normalUser, order.getOrderId());
    }
}
