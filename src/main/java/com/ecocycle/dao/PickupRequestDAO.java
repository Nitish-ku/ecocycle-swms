package com.ecocycle.dao;

import com.ecocycle.db.DBConnection;
import com.ecocycle.model.PickupRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access for pickup_requests, including the citizen-facing "my
 * requests" view and the admin-facing "assign truck / update status" flow.
 */
public class PickupRequestDAO {

    private static final String SELECT_BASE =
            "SELECT pr.*, u.name AS citizen_name, t.plate_number AS truck_plate " +
            "FROM pickup_requests pr " +
            "JOIN users u ON pr.user_id = u.user_id " +
            "LEFT JOIN trucks t ON pr.truck_id = t.truck_id ";

    public int create(PickupRequest request) throws SQLException {
        String sql = "INSERT INTO pickup_requests (user_id, address, waste_type, preferred_date, status) " +
                "VALUES (?, ?, ?, ?, 'PENDING')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, request.getUserId());
            ps.setString(2, request.getAddress());
            ps.setString(3, request.getWasteType());
            ps.setDate(4, request.getPreferredDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create pickup request, no id returned.");
    }

    public List<PickupRequest> findByUser(int userId) throws SQLException {
        String sql = SELECT_BASE + "WHERE pr.user_id = ? ORDER BY pr.request_id DESC";
        List<PickupRequest> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<PickupRequest> findAll() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY pr.request_id DESC";
        List<PickupRequest> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Assigns a truck to a pending request: sets the request to ASSIGNED
     * and flips the truck to ON_ROUTE, in a single transaction so the two
     * tables never go out of sync (see SRS REQ-8, REQ-20).
     */
    public void assignTruck(int requestId, int truckId) throws SQLException {
        String updateRequest = "UPDATE pickup_requests SET truck_id = ?, status = 'ASSIGNED' " +
                "WHERE request_id = ? AND status = 'PENDING'";
        String updateTruck = "UPDATE trucks SET status = 'ON_ROUTE' WHERE truck_id = ? AND status = 'AVAILABLE'";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(updateRequest);
                 PreparedStatement ps2 = con.prepareStatement(updateTruck)) {

                ps1.setInt(1, truckId);
                ps1.setInt(2, requestId);
                int requestRows = ps1.executeUpdate();

                ps2.setInt(1, truckId);
                int truckRows = ps2.executeUpdate();

                if (requestRows == 0 || truckRows == 0) {
                    con.rollback();
                    throw new SQLException("Request is no longer pending or truck is no longer available.");
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    /** Marks a request as COLLECTED and frees up its assigned truck. */
    public void markCollected(int requestId) throws SQLException {
        String selectTruck = "SELECT truck_id FROM pickup_requests WHERE request_id = ?";
        String updateRequest = "UPDATE pickup_requests SET status = 'COLLECTED' WHERE request_id = ?";
        String updateTruck = "UPDATE trucks SET status = 'AVAILABLE' WHERE truck_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            Integer truckId = null;
            try (PreparedStatement ps = con.prepareStatement(selectTruck)) {
                ps.setInt(1, requestId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int t = rs.getInt("truck_id");
                        if (!rs.wasNull()) {
                            truckId = t;
                        }
                    }
                }
            }
            try (PreparedStatement ps1 = con.prepareStatement(updateRequest)) {
                ps1.setInt(1, requestId);
                ps1.executeUpdate();
            }
            if (truckId != null) {
                try (PreparedStatement ps2 = con.prepareStatement(updateTruck)) {
                    ps2.setInt(1, truckId);
                    ps2.executeUpdate();
                }
            }
            con.commit();
            con.setAutoCommit(true);
        }
    }

    public void cancel(int requestId) throws SQLException {
        String sql = "UPDATE pickup_requests SET status = 'CANCELLED' WHERE request_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ps.executeUpdate();
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pickup_requests WHERE status = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private PickupRequest mapRow(ResultSet rs) throws SQLException {
        PickupRequest r = new PickupRequest();
        r.setRequestId(rs.getInt("request_id"));
        r.setUserId(rs.getInt("user_id"));
        r.setCitizenName(rs.getString("citizen_name"));
        r.setAddress(rs.getString("address"));
        r.setWasteType(rs.getString("waste_type"));
        r.setPreferredDate(rs.getDate("preferred_date"));
        r.setStatus(rs.getString("status"));
        int truckId = rs.getInt("truck_id");
        r.setTruckId(rs.wasNull() ? null : truckId);
        r.setTruckPlate(rs.getString("truck_plate"));
        return r;
    }
}
