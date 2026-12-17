package com.team22.laundry.ui;

import com.team22.laundry.business.AdminService;
import com.team22.laundry.business.AppException;
import com.team22.laundry.model.Order;
import com.team22.laundry.model.OrderItem;
import com.team22.laundry.model.ServiceItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.Optional;

/** FR-2 (browse/search), FR-4 (update status), FR-5 (manage services & reports) -- Admin flows. */
public class AdminDashboardFrame extends JFrame {
    private final AppContext ctx;
    private static final String[] STATUSES = {"Received", "Washing", "Ironing", "Ready", "Delivered", "Cancelled"};

    public AdminDashboardFrame(AppContext ctx) {
        super("لوحة المدير");
        this.ctx = ctx;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(860, 600);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("استعراض الخدمات", browseServicesTab());
        tabs.addTab("البحث عن طلب", searchOrderTab());
        tabs.addTab("تحديث حالة طلب", updateStatusTab());
        tabs.addTab("إدارة الخدمات", manageServicesTab());
        tabs.addTab("تقرير الإيرادات", revenueReportTab());
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
        UiTheme.applyRtl(this);
    }

    private JPanel header() {
        JPanel p = UiTheme.paddedPanel(new BorderLayout());
        JLabel welcome = new JLabel("مرحباً " + ctx.currentUser.getFullName() + " (Admin)");
        welcome.setFont(UiTheme.FONT_BOLD);
        p.add(welcome, BorderLayout.EAST);
        JButton logout = UiTheme.plainButton("تسجيل الخروج");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame(ctx).setVisible(true);
        });
        p.add(logout, BorderLayout.WEST);
        return p;
    }

    private DefaultTableModel readOnlyModel(Object[] cols) {
        return new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    // ---------------- Browse services ----------------
    private JPanel browseServicesTab() {
        JPanel p = UiTheme.paddedPanel(new BorderLayout(0, 10));
        DefaultTableModel model = readOnlyModel(new Object[]{"#", "الصنف", "النوع", "السعر"});
        JTable table = new JTable(model);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton refresh = UiTheme.plainButton("تحديث القائمة");
        refresh.addActionListener(e -> fillServices(model));
        p.add(refresh, BorderLayout.SOUTH);
        fillServices(model);
        return p;
    }

    private void fillServices(DefaultTableModel model) {
        model.setRowCount(0);
        try {
            for (ServiceItem s : ctx.catalogService.browseServices()) {
                model.addRow(new Object[]{s.getServiceId(), s.getItemName(), s.getServiceType(),
                        String.format("%.2f", s.getUnitPrice())});
            }
        } catch (SQLException ex) {
            UiTheme.showError(this, "تعذر تحميل الخدمات: " + ex.getMessage());
        }
    }

    // ---------------- Search order ----------------
    private JPanel searchOrderTab() {
        JPanel p = UiTheme.paddedPanel(new BorderLayout(0, 10));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JTextField receiptField = new JTextField(10);
        JButton searchBtn = UiTheme.plainButton("بحث");
        top.add(new JLabel("رقم الوصل:"));
        top.add(receiptField);
        top.add(searchBtn);
        p.add(top, BorderLayout.NORTH);

        JLabel summary = UiTheme.messageLabel();
        DefaultTableModel itemsModel = readOnlyModel(new Object[]{"الخدمة #", "الكمية", "الفرعي"});
        JTable itemsTable = new JTable(itemsModel);
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(summary, BorderLayout.NORTH);
        center.add(new JScrollPane(itemsTable), BorderLayout.CENTER);
        p.add(center, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> {
            itemsModel.setRowCount(0);
            try {
                int id = Integer.parseInt(receiptField.getText().trim());
                Optional<Order> found = ctx.catalogService.searchOrderByReceiptNumber(id);
                if (found.isEmpty()) {
                    summary.setText("الطلب غير موجود");
                    return;
                }
                Order order = found.get();
                summary.setText(order.toString());
                for (OrderItem it : order.getItems()) {
                    itemsModel.addRow(new Object[]{it.getServiceId(), it.getQuantity(),
                            String.format("%.2f", it.getSubtotal())});
                }
            } catch (NumberFormatException nfe) {
                summary.setText("أدخل رقم وصل صحيح");
            } catch (SQLException ex) {
                UiTheme.showError(this, "خطأ في النظام: " + ex.getMessage());
            }
        });
        return p;
    }

    // ---------------- Update status ----------------
    private JPanel updateStatusTab() {
        JPanel p = UiTheme.paddedPanel(new FlowLayout(FlowLayout.CENTER, 10, 16));
        JTextField receiptField = new JTextField(10);
        JComboBox<String> statusCombo = new JComboBox<>(STATUSES);
        JButton updateBtn = UiTheme.primaryButton("تحديث الحالة");
        JLabel result = UiTheme.messageLabel();

        updateBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(receiptField.getText().trim());
                ctx.orderService.updateStatus(ctx.currentUser, id, (String) statusCombo.getSelectedItem());
                result.setForeground(UiTheme.TEAL);
                result.setText("تم تحديث الحالة بنجاح");
            } catch (NumberFormatException nfe) {
                result.setForeground(UiTheme.DANGER);
                result.setText("أدخل رقم وصل صحيح");
            } catch (AppException ex) {
                result.setForeground(UiTheme.DANGER);
                result.setText(ex.getMessage());
            } catch (SQLException ex) {
                UiTheme.showError(this, "خطأ في النظام: " + ex.getMessage());
            }
        });

        JPanel form = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        form.add(new JLabel("رقم الوصل:"));
        form.add(receiptField);
        form.add(new JLabel("الحالة الجديدة:"));
        form.add(statusCombo);
        form.add(updateBtn);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(form, BorderLayout.NORTH);
        result.setHorizontalAlignment(SwingConstants.CENTER);
        result.setFont(UiTheme.FONT_BOLD);
        wrap.add(result, BorderLayout.CENTER);
        return wrap;
    }

    // ---------------- Manage services (CRUD) ----------------
    private DefaultTableModel manageModel;

    private JPanel manageServicesTab() {
        JPanel p = UiTheme.paddedPanel(new BorderLayout(0, 10));
        manageModel = readOnlyModel(new Object[]{"#", "الصنف", "النوع", "السعر"});
        JTable table = new JTable(manageModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        fillServices(manageModel);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        JButton addBtn = UiTheme.plainButton("إضافة خدمة");
        JButton editPriceBtn = UiTheme.plainButton("تعديل السعر");
        JButton deleteBtn = UiTheme.plainButton("حذف الخدمة المحددة");
        btns.add(addBtn);
        btns.add(editPriceBtn);
        btns.add(deleteBtn);
        p.add(btns, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> showAddServiceDialog());

        editPriceBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                UiTheme.showError(this, "اختر خدمة من الجدول أولاً");
                return;
            }
            int serviceId = (int) manageModel.getValueAt(row, 0);
            String current = manageModel.getValueAt(row, 3).toString();
            String input = JOptionPane.showInputDialog(this, "السعر الجديد:", current);
            if (input == null) return;
            try {
                double price = Double.parseDouble(input.trim());
                ctx.adminService.updateServicePrice(ctx.currentUser, serviceId, price);
                fillServices(manageModel);
            } catch (NumberFormatException nfe) {
                UiTheme.showError(this, "أدخل سعراً صحيحاً");
            } catch (AppException ex) {
                UiTheme.showError(this, ex.getMessage());
            } catch (SQLException ex) {
                UiTheme.showError(this, "خطأ في النظام: " + ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                UiTheme.showError(this, "اختر خدمة من الجدول أولاً");
                return;
            }
            int serviceId = (int) manageModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "تأكيد حذف هذه الخدمة؟", "تأكيد",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            try {
                ctx.adminService.deleteService(ctx.currentUser, serviceId);
                fillServices(manageModel);
            } catch (AppException ex) {
                UiTheme.showError(this, ex.getMessage());
            } catch (SQLException ex) {
                UiTheme.showError(this, "خطأ في النظام: " + ex.getMessage());
            }
        });

        return p;
    }

    private void showAddServiceDialog() {
        JTextField nameField = new JTextField();
        JTextField typeField = new JTextField();
        JTextField priceField = new JTextField();
        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("اسم القطعة:"));
        form.add(nameField);
        form.add(new JLabel("نوع الخدمة:"));
        form.add(typeField);
        form.add(new JLabel("السعر:"));
        form.add(priceField);
        UiTheme.applyRtl(form);

        int result = JOptionPane.showConfirmDialog(this, form, "إضافة خدمة جديدة", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            ctx.adminService.addService(ctx.currentUser, nameField.getText().trim(), typeField.getText().trim(), price);
            fillServices(manageModel);
        } catch (NumberFormatException nfe) {
            UiTheme.showError(this, "أدخل سعراً صحيحاً");
        } catch (AppException ex) {
            UiTheme.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            UiTheme.showError(this, "خطأ في النظام: " + ex.getMessage());
        }
    }

    // ---------------- Revenue report ----------------
    private JPanel revenueReportTab() {
        JPanel p = UiTheme.paddedPanel(new BorderLayout(0, 14));
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(UiTheme.FONT_NORMAL);
        area.setLineWrap(true);
        area.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JButton generate = UiTheme.primaryButton("عرض التقرير");
        generate.addActionListener(e -> {
            try {
                AdminService.RevenueReport r = ctx.adminService.getRevenueReport(ctx.currentUser);
                area.setText(r.toString().replace(" | ", "\n"));
            } catch (AppException ex) {
                UiTheme.showError(this, ex.getMessage());
            } catch (SQLException ex) {
                UiTheme.showError(this, "خطأ في النظام: " + ex.getMessage());
            }
        });

        JPanel north = new JPanel(new FlowLayout(FlowLayout.CENTER));
        north.add(generate);
        p.add(north, BorderLayout.NORTH);
        p.add(new JScrollPane(area), BorderLayout.CENTER);
        return p;
    }
}
