package com.team22.laundry.data;

import com.team22.laundry.model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderItemDAO {
    private final Connection conn;

    public OrderItemDAO(Connection conn) {
        this.conn = conn;
    }

    // Create
    public OrderItem create(OrderItem item) throws SQLException {
        String sql = "INSERT INTO orders_items(order_id, service_id, quantity, subtotal) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getServiceId());
            ps.setInt(3, item.getQuantity());
            ps.setDouble(4, item.getSubtotal());
            ps.executeUpdate();
        }
        item.setDetailId(lastInsertId());
        return item;
    }

    private int lastInsertId() throws SQLException {
        try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT last_insert_rowid()")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Read (by id)
    public Optional<OrderItem> findById(int detailId) throws SQLException {
        String sql = "SELECT * FROM orders_items WHERE detail_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detailId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    // Read (all lines of one order)
    public List<OrderItem> findByOrderId(int orderId) throws SQLException {
        List<OrderItem> result = new ArrayList<>();
        String sql = "SELECT * FROM orders_items WHERE order_id = ? ORDER BY detail_id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(map(rs));
            }
        }
        return result;
    }

    // Update
    public boolean update(OrderItem item) throws SQLException {
        String sql = "UPDATE orders_items SET quantity=?, subtotal=? WHERE detail_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getQuantity());
            ps.setDouble(2, item.getSubtotal());
            ps.setInt(3, item.getDetailId());
            return ps.executeUpdate() > 0;
        }
    }

    // Delete
    public boolean delete(int detailId) throws SQLException {
        String sql = "DELETE FROM orders_items WHERE detail_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detailId);
            return ps.executeUpdate() > 0;
        }
    }

    private OrderItem map(ResultSet rs) throws SQLException {
        return new OrderItem(
                rs.getInt("detail_id"),
                rs.getInt("order_id"),
                rs.getInt("service_id"),
                rs.getInt("quantity"),
                rs.getDouble("subtotal")
        );
    }
}
