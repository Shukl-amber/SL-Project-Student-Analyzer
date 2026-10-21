package com.courierflow.repository;

import com.courierflow.model.Payment;
import com.courierflow.patterns.singleton.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PaymentRepository {

    public Payment save(Payment payment) {
        String sql = "INSERT INTO payments (shipment_id, payment_method, amount, status, transaction_reference) " +
                     "VALUES (?, ?, ?, ?, ?)";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, payment.getShipmentId());
            stmt.setString(2, payment.getPaymentMethod());
            stmt.setDouble(3, payment.getAmount());
            stmt.setString(4, payment.getStatus());
            stmt.setString(5, payment.getTransactionReference());

            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    payment.setId(keys.getInt(1));
                }
            }
        } catch (Exception e) {
            System.err.println("[PaymentRepository] Error saving payment: " + e.getMessage());
            throw new RuntimeException("Database error saving payment: " + e.getMessage(), e);
        }
        return payment;
    }

    public Optional<Payment> findById(int id) {
        String sql = "SELECT * FROM payments WHERE id = ?";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (Exception e) {
            System.err.println("[PaymentRepository] Error finding payment: " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<Payment> findByShipmentId(int shipmentId) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE shipment_id = ? ORDER BY id DESC";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, shipmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (Exception e) {
            System.err.println("[PaymentRepository] Error finding payments for shipment: " + e.getMessage());
        }
        return list;
    }

    private Payment mapResultSet(ResultSet rs) throws Exception {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setShipmentId(rs.getInt("shipment_id"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setAmount(rs.getDouble("amount"));
        p.setStatus(rs.getString("status"));
        p.setTransactionReference(rs.getString("transaction_reference"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
