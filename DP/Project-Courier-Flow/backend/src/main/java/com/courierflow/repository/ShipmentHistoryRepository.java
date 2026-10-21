package com.courierflow.repository;

import com.courierflow.model.ShipmentHistory;
import com.courierflow.patterns.singleton.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ShipmentHistoryRepository {

    public ShipmentHistory save(ShipmentHistory history) {
        String sql = "INSERT INTO shipment_history (shipment_id, old_status, new_status, changed_by) " +
                     "VALUES (?, ?, ?, ?)";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, history.getShipmentId());
            stmt.setString(2, history.getOldStatus());
            stmt.setString(3, history.getNewStatus());
            if (history.getChangedBy() != null) {
                stmt.setInt(4, history.getChangedBy());
            } else {
                stmt.setNull(4, java.sql.Types.INTEGER);
            }

            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    history.setId(keys.getInt(1));
                }
            }
        } catch (Exception e) {
            System.err.println("[ShipmentHistoryRepository] Error saving history: " + e.getMessage());
        }
        return history;
    }

    public List<ShipmentHistory> findByShipmentId(int shipmentId) {
        List<ShipmentHistory> list = new ArrayList<>();
        String sql = "SELECT * FROM shipment_history WHERE shipment_id = ? ORDER BY id ASC";
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, shipmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ShipmentHistory h = new ShipmentHistory();
                    h.setId(rs.getInt("id"));
                    h.setShipmentId(rs.getInt("shipment_id"));
                    h.setOldStatus(rs.getString("old_status"));
                    h.setNewStatus(rs.getString("new_status"));
                    int changedBy = rs.getInt("changed_by");
                    if (!rs.wasNull()) {
                        h.setChangedBy(changedBy);
                    }
                    h.setChangedAt(rs.getTimestamp("changed_at"));
                    list.add(h);
                }
            }
        } catch (Exception e) {
            System.err.println("[ShipmentHistoryRepository] Error fetching history: " + e.getMessage());
        }
        return list;
    }
}
