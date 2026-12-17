package com.team22.laundry;

import com.team22.laundry.business.CatalogService;
import com.team22.laundry.data.*;
import com.team22.laundry.model.*;
import org.junit.Before;
import org.junit.Test;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

/** Covers TC-04, TC-05, TC-06 (FR-2: Browse Services & Search Orders). */
public class CatalogServiceTest {
    private CatalogService catalogService;
    private OrderDAO orderDAO;

    @Before
    public void setUp() throws Exception {
        Connection conn = DatabaseManager.connect("jdbc:sqlite::memory:");
        DatabaseManager.initializeSchema(conn);
        ServiceDAO serviceDAO = new ServiceDAO(conn);
        orderDAO = new OrderDAO(conn);
        OrderItemDAO orderItemDAO = new OrderItemDAO(conn);
        UserDAO userDAO = new UserDAO(conn);
        catalogService = new CatalogService(serviceDAO, orderDAO, orderItemDAO);

        serviceDAO.create(new ServiceItem(0, "Shirt", "Wash", 1.5));
        serviceDAO.create(new ServiceItem(0, "Pants", "Wash", 2.0));
        userDAO.create(new User(0, "Test User", "0790000000", "user1", "user123", "User"));
    }

    @Test
    public void TC04_browseServices_returnsAllServicesWithPrices() throws Exception {
        List<ServiceItem> services = catalogService.browseServices();
        assertEquals(2, services.size());
    }

    @Test
    public void TC05_searchExistingReceiptNumber_returnsOrderDetailsAndStatus() throws Exception {
        Order order = orderDAO.create(new Order(0, 1, null, 10.0, "Received"));
        Optional<Order> found = catalogService.searchOrderByReceiptNumber(order.getOrderId());
        assertTrue(found.isPresent());
        assertEquals("Received", found.get().getStatus());
    }

    @Test
    public void TC06_searchNonExistentReceiptNumber_returnsNotFound() throws Exception {
        Optional<Order> found = catalogService.searchOrderByReceiptNumber(9999);
        assertTrue(found.isEmpty());
    }
}
