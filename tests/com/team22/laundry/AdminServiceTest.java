package com.team22.laundry;

import com.team22.laundry.business.AdminService;
import com.team22.laundry.business.AppException;
import com.team22.laundry.data.*;
import com.team22.laundry.model.*;
import org.junit.Before;
import org.junit.Test;

import java.sql.Connection;

import static org.junit.Assert.*;

/** Covers TC-12 to TC-14 (FR-5: Manage Services & Prices, Reports; NFR-3: RBAC). */
public class AdminServiceTest {
    private AdminService adminService;
    private ServiceDAO serviceDAO;
    private OrderDAO orderDAO;
    private User admin;
    private User normalUser;

    @Before
    public void setUp() throws Exception {
        Connection conn = DatabaseManager.connect("jdbc:sqlite::memory:");
        DatabaseManager.initializeSchema(conn);
        serviceDAO = new ServiceDAO(conn);
        orderDAO = new OrderDAO(conn);
        UserDAO userDAO = new UserDAO(conn);

        adminService = new AdminService(serviceDAO, orderDAO);

        admin = userDAO.create(new User(0, "Admin", "077", "admin", "pass", "Admin"));
        normalUser = userDAO.create(new User(0, "User", "079", "user1", "pass", "User"));
    }

    @Test(expected = AppException.class)
    public void TC12_normalUserCannotManageServices_accessDenied() throws Exception {
        adminService.addService(normalUser, "Shirt", "Wash", 1.5);
    }

    @Test
    public void TC13_adminCanAddEditDeleteService_changesReflectImmediately() throws Exception {
        ServiceItem s = adminService.addService(admin, "Shirt", "Wash", 1.5);
        assertTrue(serviceDAO.findById(s.getServiceId()).isPresent());

        adminService.updateServicePrice(admin, s.getServiceId(), 2.0);
        assertEquals(2.0, serviceDAO.findById(s.getServiceId()).get().getUnitPrice(), 0.001);

        adminService.deleteService(admin, s.getServiceId());
        assertTrue(serviceDAO.findById(s.getServiceId()).isEmpty());
    }

    @Test
    public void TC14_revenueReport_sumsNonCancelledOrdersCorrectly() throws Exception {
        orderDAO.create(new Order(0, normalUser.getUserId(), null, 10.0, "Delivered"));
        orderDAO.create(new Order(0, normalUser.getUserId(), null, 5.0, "Washing"));
        orderDAO.create(new Order(0, normalUser.getUserId(), null, 7.0, "Cancelled"));

        AdminService.RevenueReport report = adminService.getRevenueReport(admin);
        assertEquals(3, report.totalOrders);
        assertEquals(1, report.completedOrders);
        assertEquals(1, report.inProgressOrders);
        assertEquals(1, report.cancelledOrders);
        assertEquals(15.0, report.totalRevenue, 0.001);
    }
}
