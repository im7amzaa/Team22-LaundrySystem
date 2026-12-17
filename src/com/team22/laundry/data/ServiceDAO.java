package com.team22.laundry.data;

import com.team22.laundry.model.ServiceItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ServiceDAO {
    private final Connection conn;

    public ServiceDAO(Connection conn) {
        this.conn = conn;
    }

    // Create
    public ServiceItem create(ServiceItem s) throws SQLException {
        String sql = "INSERT INTO services(item_name, service_type, unit_price) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getItemName());
            ps.setString(2, s.getServiceType());
            ps.setDouble(3, s.getUnitPrice());
            ps.executeUpdate();
        }
        s.setServiceId(lastInsertId());
        return s;
    }

    private int lastInsertId() throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Read (by id)
    public Optional<ServiceItem> findById(int id) throws SQLException {
        String sql = "SELECT * FROM services WHERE service_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    // Read (all)
    public List<ServiceItem> findAll() throws SQLException {
        List<ServiceItem> result = new ArrayList<>();
        String sql = "SELECT * FROM services ORDER BY service_id";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) result.add(map(rs));
        }
        return result;
    }

    // Update
    public boolean update(ServiceItem s) throws SQLException {
        String sql = "UPDATE services SET item_name=?, service_type=?, unit_price=? WHERE service_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getItemName());
            ps.setString(2, s.getServiceType());
            ps.setDouble(3, s.getUnitPrice());
            ps.setInt(4, s.getServiceId());
            return ps.executeUpdate() > 0;
        }
    }

    // Delete
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM services WHERE service_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private ServiceItem map(ResultSet rs) throws SQLException {
        return new ServiceItem(
                rs.getInt("service_id"),
                rs.getString("item_name"),
                rs.getString("service_type"),
                rs.getDouble("unit_price")
        );
    }
}
