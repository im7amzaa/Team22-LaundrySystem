package com.team22.laundry;

import com.team22.laundry.business.AuthService;
import com.team22.laundry.data.DatabaseManager;
import com.team22.laundry.data.UserDAO;
import com.team22.laundry.model.User;
import org.junit.Before;
import org.junit.Test;

import java.sql.Connection;

import static org.junit.Assert.*;

/** Covers TC-01, TC-02, TC-03 (FR-1: Authentication & Role Validation). */
public class AuthServiceTest {
    private AuthService authService;

    @Before
    public void setUp() throws Exception {
        Connection conn = DatabaseManager.connect("jdbc:sqlite::memory:");
        DatabaseManager.initializeSchema(conn);
        UserDAO userDAO = new UserDAO(conn);
        userDAO.create(new User(0, "Test Admin", "0770000000", "admin", "admin123", "Admin"));
        userDAO.create(new User(0, "Test User", "0790000000", "user1", "user123", "User"));
        authService = new AuthService(userDAO);
    }

    @Test
    public void TC01_correctCredentials_loginSucceedsAndRoutesByRole() throws Exception {
        AuthService.LoginResult result = authService.login("admin", "admin123");
        assertTrue(result.isOk());
        assertEquals("Admin", result.getUser().getRole());
    }

    @Test
    public void TC02_wrongPassword_loginIsRejected() throws Exception {
        AuthService.LoginResult result = authService.login("admin", "wrongpass");
        assertFalse(result.isOk());
    }

    @Test
    public void TC03_unknownUsername_loginIsRejected() throws Exception {
        AuthService.LoginResult result = authService.login("ghost", "whatever");
        assertFalse(result.isOk());
    }
}
