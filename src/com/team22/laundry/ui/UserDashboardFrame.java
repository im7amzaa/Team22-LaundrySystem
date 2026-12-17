package com.team22.laundry.ui;

import com.team22.laundry.business.AppException;
import com.team22.laundry.business.OrderService;
import com.team22.laundry.model.Order;
import com.team22.laundry.model.OrderItem;
import com.team22.laundry.model.ServiceItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** FR-2 (browse/search), FR-3 (create order), FR-4 (cancel order) -- User-facing flows. */
public class UserDashboardFrame extends JFrame {
    private final AppContext ctx;

    public UserDashboardFrame(AppContext ctx) {
        super("لوحة المستخدم");
        this.ctx = ctx;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("استعراض الخدمات", browseServicesTab());
        tabs.addTab("إنشاء طلب جديد", createOrderTab());
        tabs.addTab("البحث عن طلب", searchOrderTab());
        tabs.addTab("إلغاء طلب", cancelOrderTab());
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
        UiTheme.applyRtl(this);
    }

    private JPanel header() {
        JPanel p = UiTheme.paddedPanel(new BorderLayout());
        JLabel welcome = new JLabel("مرحباً " + ctx.currentUser.getFullName() + " (User)");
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

    // ---------------- Browse services ----------------
    private JPanel browseServicesTab() {
        JPanel p = UiTheme.paddedPanel(new BorderLayout(0, 10));
        DefaultTableModel model = servicesTableModel();
        JTable table = new JTable(model);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refresh = UiTheme.plainButton("تحديث القائمة");
        refresh.addActionListener(e -> fillServicesTable(model));
        p.add(refresh, BorderLayout.SOUTH);
        fillServicesTable(model);
        return p;
    }

    private DefaultTableModel servicesTableModel() {
        return new DefaultTableModel(new Object[]{"#", "الصنف", "النوع", "السعر"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private void fillServicesTable(DefaultTableModel model) {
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

    // ---------------- Create order ----------------
    private final List<OrderService.OrderLineRequest> cart = new ArrayList<>();
    private DefaultTableModel cartModel;
    private JComboBox<ServiceItem> serviceCombo;

    private JPanel createOrderTab() {
        JPanel p = UiTheme.paddedPanel(new BorderLayout(0, 10));

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        serviceCombo = new JComboBox<>();
        refreshServiceCombo();
        serviceCombo.setPreferredSize(new Dimension(260, 28));
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        JButton addBtn = UiTheme.plainButton("أضف للطلب");
        addRow.add(new JLabel("الخدمة:"));
        addRow.add(serviceCombo);
        addRow.add(new JLabel("الكمية:"));
        addRow.add(qtySpinner);
        addRow.add(addBtn);
        p.add(addRow, BorderLayout.NORTH);

        cartModel = new DefaultTableModel(new Object[]{"الخدمة", "الكمية"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable cartTable = new JTable(cartModel);
        p.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        addBtn.addActionListener(e -> {
            ServiceItem selected = (ServiceItem) serviceCombo.getSelectedItem();
            if (selected == null) return;
            int qty = (Integer) qtySpinner.getValue();
            cart.add(new OrderService.OrderLineRequest(selected.getServiceId(), qty));
            cartModel.addRow(new Object[]{selected.getItemName() + " (" + selected.getServiceType() + ")", qty});
        });

        JPanel south = new JPanel(new BorderLayout());
        JButton removeBtn = UiTheme.plainButton("إزالة السطر المحدد");
        removeBtn.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row >= 0) {
                cart.remove(row);
                cartModel.removeRow(row);
            }
        });
        JButton confirmBtn = UiTheme.primaryButton("تأكيد الطلب");
        confirmBtn.addActionListener(e -> confirmOrder());
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        btns.add(confirmBtn);
        btns.add(removeBtn);
        south.add(btns, BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private void refreshServiceCombo() {
        serviceCombo.removeAllItems();
        try {
            for (ServiceItem s : ctx.catalogService.browseServices()) {
                serviceCombo.addItem(s);
            }
        } catch (SQLException ex) {
            UiTheme.showError(this, "تعذر تحميل الخدمات: " + ex.getMessage());
        }
    }

    private void confirmOrder() {
        if (cart.isEmpty()) {
            UiTheme.showError(this, "أضف قطعة واحدة على الأقل قبل تأكيد الطلب");
            return;
        }
        try {
            Order order = ctx.orderService.createOrder(ctx.currentUser.getUserId(), new ArrayList<>(cart));
            UiTheme.showInfo(this, "تم إنشاء الطلب بنجاح\nرقم الوصل: " + order.getOrderId()
                    + "\nالإجمالي: " + String.format("%.2f", order.getTotalAmount()));
            cart.clear();
            cartModel.setRowCount(0);
        } catch (AppException ex) {
            UiTheme.showError(this, "تعذر إنشاء الطلب: " + ex.getMessage());
        } catch (SQLException ex) {
            UiTheme.showError(this, "خطأ في النظام: " + ex.getMessage());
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
        DefaultTableModel itemsModel = new DefaultTableModel(new Object[]{"الخدمة #", "الكمية", "الفرعي"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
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

    // ---------------- Cancel order ----------------
    private JPanel cancelOrderTab() {
        JPanel p = UiTheme.paddedPanel(new FlowLayout(FlowLayout.CENTER, 10, 16));
        JTextField receiptField = new JTextField(10);
        JButton cancelBtn = UiTheme.primaryButton("إلغاء الطلب");
        JLabel result = UiTheme.messageLabel();

        cancelBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(receiptField.getText().trim());
                ctx.orderService.cancelOrder(ctx.currentUser, id);
                result.setForeground(UiTheme.TEAL);
                result.setText("تم إلغاء الطلب بنجاح");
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

        p.add(new JLabel("رقم الوصل المراد إلغاؤه:"));
        p.add(receiptField);
        p.add(cancelBtn);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(p, BorderLayout.NORTH);
        result.setHorizontalAlignment(SwingConstants.CENTER);
        result.setFont(UiTheme.FONT_BOLD);
        wrap.add(result, BorderLayout.CENTER);
        return wrap;
    }
}
