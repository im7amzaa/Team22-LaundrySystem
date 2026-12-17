package com.team22.laundry.ui;

import com.team22.laundry.business.AdminService;
import com.team22.laundry.business.AuthService;
import com.team22.laundry.business.CatalogService;
import com.team22.laundry.business.OrderService;
import com.team22.laundry.model.User;

/**
 * Small holder shared across GUI frames: the business-logic services (same
 * ones Main.java/the console UI uses) plus whoever is currently logged in.
 * Keeping this separate means the Frontend layer never touches data/ directly.
 */
public class AppContext {
    public final AuthService authService;
    public final CatalogService catalogService;
    public final OrderService orderService;
    public final AdminService adminService;
    public User currentUser;

    public AppContext(AuthService authService, CatalogService catalogService,
                       OrderService orderService, AdminService adminService) {
        this.authService = authService;
        this.catalogService = catalogService;
        this.orderService = orderService;
        this.adminService = adminService;
    }
}
