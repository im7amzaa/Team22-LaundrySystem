package com.team22.laundry.ui;

import com.team22.laundry.business.AuthService;
import com.team22.laundry.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/** FR-1: Authentication & Role Validation -- routes to the matching dashboard by role. */
public class LoginFrame extends JFrame {
    private final AppContext ctx;
    private final JTextField usernameField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);
    private final JLabel statusLabel = UiTheme.messageLabel();

    public LoginFrame(AppContext ctx) {
        super("نظام إدارة وتتبع طلبات الغسيل -- تسجيل الدخول");
        this.ctx = ctx;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 320);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = UiTheme.paddedPanel(new BorderLayout(10, 16));
        root.add(UiTheme.titleLabel("تسجيل الدخول"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 12));
        form.add(new JLabel("اسم المستخدم:"));
        form.add(usernameField);
        form.add(new JLabel("كلمة المرور:"));
        form.add(passwordField);
        root.add(form, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(6, 6));
        statusLabel.setForeground(UiTheme.DANGER);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        south.add(statusLabel, BorderLayout.NORTH);

        JButton loginBtn = UiTheme.primaryButton("دخول");
        loginBtn.addActionListener(this::onLogin);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnRow.add(loginBtn);
        south.add(btnRow, BorderLayout.SOUTH);

        JLabel hint = new JLabel("<html><center>تجريبي: admin/admin123 (Admin)<br>user1/user123 (User)</center></html>");
        hint.setFont(hint.getFont().deriveFont(Font.PLAIN, 11f));
        hint.setForeground(Color.GRAY);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        south.add(hint, BorderLayout.CENTER);

        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(loginBtn);
        UiTheme.applyRtl(this);
    }

    private void onLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        try {
            AuthService.LoginResult result = ctx.authService.login(username, password);
            if (!result.isOk()) {
                statusLabel.setText(result.getMessage());
                return;
            }
            User user = result.getUser();
            ctx.currentUser = user;
            dispose();
            JFrame dashboard = user.isAdmin() ? new AdminDashboardFrame(ctx) : new UserDashboardFrame(ctx);
            dashboard.setVisible(true);
        } catch (Exception ex) {
            UiTheme.showError(this, "خطأ في النظام: " + ex.getMessage());
        }
    }
}
