package com.team22.laundry.business;

import com.team22.laundry.data.UserDAO;
import com.team22.laundry.model.User;

import java.sql.SQLException;
import java.util.Optional;

/**
 * FR-1: Authentication & Role Validation.
 */
public class AuthService {
    private final UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public static class LoginResult {
        private final boolean ok;
        private final String message;
        private final User user;

        private LoginResult(boolean ok, String message, User user) {
            this.ok = ok;
            this.message = message;
            this.user = user;
        }

        public static LoginResult success(User user) {
            return new LoginResult(true, "تم تسجيل الدخول بنجاح", user);
        }

        public static LoginResult failure(String message) {
            return new LoginResult(false, message, null);
        }

        public boolean isOk() { return ok; }
        public String getMessage() { return message; }
        public User getUser() { return user; }
    }

    public LoginResult login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            return LoginResult.failure("اسم المستخدم غير موجود");
        }
        if (password == null || password.isEmpty()) {
            return LoginResult.failure("كلمة المرور غير صحيحة");
        }
        Optional<User> found = userDAO.findByUsername(username.trim());
        if (found.isEmpty()) {
            return LoginResult.failure("اسم المستخدم غير موجود");
        }
        User user = found.get();
        if (!user.getPassword().equals(password)) {
            return LoginResult.failure("كلمة المرور غير صحيحة");
        }
        return LoginResult.success(user);
    }

    public User register(String fullName, String phone, String username, String password, String role)
            throws SQLException, AppException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new AppException("الاسم الكامل مطلوب");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new AppException("اسم المستخدم مطلوب");
        }
        if (password == null || password.isEmpty()) {
            throw new AppException("كلمة المرور مطلوبة");
        }
        String normalizedRole = "User";
        if (role != null && !role.trim().isEmpty()) {
            if ("Admin".equalsIgnoreCase(role.trim())) {
                normalizedRole = "Admin";
            } else if ("User".equalsIgnoreCase(role.trim())) {
                normalizedRole = "User";
            } else {
                throw new AppException("الدور غير صالح: " + role);
            }
        }
        String cleanUsername = username.trim();
        if (userDAO.findByUsername(cleanUsername).isPresent()) {
            throw new AppException("اسم المستخدم مستخدم مسبقاً");
        }
        String cleanPhone = (phone == null || phone.trim().isEmpty()) ? null : phone.trim();
        return userDAO.create(new User(0, fullName.trim(), cleanPhone, cleanUsername, password, normalizedRole));
    }
}
