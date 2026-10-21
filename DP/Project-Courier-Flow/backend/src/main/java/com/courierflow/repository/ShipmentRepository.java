package com.courierflow.repository;

import com.courierflow.model.Shipment;
import com.courierflow.patterns.singleton.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;

public class ShipmentRepository {

    public Shipment save(Shipment shipment) {
        String sql = "INSERT INTO shipments (tracking_number, customer_id, sender_name, sender_phone, sender_address, " +
                     "receiver_name, receiver_phone, receiver_address, package_weight, package_type, delivery_type, " +
                     "delivery_cost, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, shipment.getTrackingNumber());
            stmt.setInt(2, shipment.getCustomerId());
            stmt.setString(3, shipment.getSenderName());
            stmt.setString(4, shipment.getSenderPhone());
            stmt.setString(5, shipment.getSenderAddress());
            stmt.setString(6, shipment.getReceiverName());
            stmt.setString(7, shipment.getReceiverPhone());
            stmt.setString(8, shipment.getReceiverAddress());
            stmt.setDouble(9, shipment.getPackageWeight());
            stmt.setString(10, shipment.getPackageType());
            stmt.setString(11, shipment.getDeliveryType());
            stmt.setDouble(12, shipment.getDeliveryCost());
            stmt.setString(13, shipment.getStatus());

            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    shipment.setId(keys.getInt(1));
                }
            }
        } catch (Exception e) {
            System.err.println("[ShipmentRepository] Error saving shipment: " + e.getMessage());
            throw new RuntimeException("Database error saving shipment: " + e.getMessage(), e);
        }
        return shipment;
    }

    public Optional<Shipment> findById(int id) {
        String sql = "SELECT * FROM shipments WHERE id = ?";
        return querySingle(sql, stmt -> stmt.setInt(1, id));
    }

    public Optional<Shipment> findByTrackingNumber(String trackingNumber) {
        String sql = "SELECT * FROM shipments WHERE tracking_number = ?";
        return querySingle(sql, stmt -> stmt.setString(1, trackingNumber));
    }

    public List<Shipment> findByCustomerId(int customerId) {
        String sql = "SELECT * FROM shipments WHERE customer_id = ? ORDER BY id DESC";
        return queryList(sql, stmt -> stmt.setInt(1, customerId));
    }

    public List<Shipment> findAll(String search, String status) {
        StringBuilder sql = new StringBuilder("SELECT * FROM shipments WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status)) {
            sql.append("AND status = ? ");
            params.add(status.trim());
        }

        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (tracking_number LIKE ? OR sender_name LIKE ? OR receiver_name LIKE ? OR receiver_address LIKE ?) ");
            String wild = "%" + search.trim() + "%";
            params.add(wild);
            params.add(wild);
            params.add(wild);
            params.add(wild);
        }

        sql.append("ORDER BY id DESC");
        return queryList(sql.toString(), stmt -> {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
        });
    }

    public boolean updateStatus(int id, String newStatus) {
        String sql = "UPDATE shipments SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("[ShipmentRepository] Error updating status: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Integer> getAnalytics() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("total", 0);
        stats.put("inTransit", 0);
        stats.put("delivered", 0);
        stats.put("paymentPending", 0);
        stats.put("failed", 0);

        String sql = "SELECT status, COUNT(*) as count FROM shipments GROUP BY status";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            int total = 0;
            while (rs.next()) {
                String st = rs.getString("status");
                int cnt = rs.getInt("count");
                total += cnt;
                if ("IN_TRANSIT".equalsIgnoreCase(st) || "OUT_FOR_DELIVERY".equalsIgnoreCase(st) || "ASSIGNED".equalsIgnoreCase(st) || "PICKED_UP".equalsIgnoreCase(st)) {
                    stats.put("inTransit", stats.get("inTransit") + cnt);
                } else if ("DELIVERED".equalsIgnoreCase(st)) {
                    stats.put("delivered", stats.get("delivered") + cnt);
                } else if ("PAYMENT_PENDING".equalsIgnoreCase(st) || "CREATED".equalsIgnoreCase(st)) {
                    stats.put("paymentPending", stats.get("paymentPending") + cnt);
                } else if ("PAYMENT_FAILED".equalsIgnoreCase(st) || "DELIVERY_FAILED".equalsIgnoreCase(st) || "CANCELLED".equalsIgnoreCase(st)) {
                    stats.put("failed", stats.get("failed") + cnt);
                }
            }
            stats.put("total", total);
        } catch (Exception e) {
            System.err.println("[ShipmentRepository] Error computing analytics: " + e.getMessage());
        }
        return stats;
    }

    private Optional<Shipment> querySingle(String sql, StatementConsumer consumer) {
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            consumer.accept(stmt);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (Exception e) {
            System.err.println("[ShipmentRepository] Query error: " + e.getMessage());
        }
        return Optional.empty();
    }

    private List<Shipment> queryList(String sql, StatementConsumer consumer) {
        List<Shipment> list = new ArrayList<>();
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            consumer.accept(stmt);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (Exception e) {
            System.err.println("[ShipmentRepository] Query list error: " + e.getMessage());
        }
        return list;
    }

    private Shipment mapResultSet(ResultSet rs) throws Exception {
        Shipment s = new Shipment();
        s.setId(rs.getInt("id"));
        s.setTrackingNumber(rs.getString("tracking_number"));
        s.setCustomerId(rs.getInt("customer_id"));
        s.setSenderName(rs.getString("sender_name"));
        s.setSenderPhone(rs.getString("sender_phone"));
        s.setSenderAddress(rs.getString("sender_address"));
        s.setReceiverName(rs.getString("receiver_name"));
        s.setReceiverPhone(rs.getString("receiver_phone"));
        s.setReceiverAddress(rs.getString("receiver_address"));
        s.setPackageWeight(rs.getDouble("package_weight"));
        s.setPackageType(rs.getString("package_type"));
        s.setDeliveryType(rs.getString("delivery_type"));
        s.setDeliveryCost(rs.getDouble("delivery_cost"));
        s.setStatus(rs.getString("status"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        s.setUpdatedAt(rs.getTimestamp("updated_at"));
        return s;
    }

    @FunctionalInterface
    private interface StatementConsumer {
        void accept(PreparedStatement stmt) throws Exception;
    }
}
