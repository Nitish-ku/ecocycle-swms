package com.ecocycle.dao;

import com.ecocycle.db.DBConnection;
import com.ecocycle.model.Complaint;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access for complaints, including the citizen-facing "my complaints"
 * view and the admin-facing status update flow.
 */
public class ComplaintDAO {

    private static final String SELECT_BASE =
            "SELECT c.*, u.name AS citizen_name, b.location AS bin_location " +
            "FROM complaints c " +
            "JOIN users u ON c.user_id = u.user_id " +
            "LEFT JOIN bins b ON c.bin_id = b.bin_id ";

    public int create(Complaint complaint) throws SQLException {
        String sql = "INSERT INTO complaints (user_id, bin_id, description, status) VALUES (?, ?, ?, 'OPEN')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, complaint.getUserId());
            if (complaint.getBinId() != null) {
                ps.setInt(2, complaint.getBinId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, complaint.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create complaint, no id returned.");
    }

    public List<Complaint> findByUser(int userId) throws SQLException {
        String sql = SELECT_BASE + "WHERE c.user_id = ? ORDER BY c.complaint_id DESC";
        List<Complaint> list = new ArrayList<>();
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

    public List<Complaint> findAll() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY c.complaint_id DESC";
        List<Complaint> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void updateStatus(int complaintId, String status) throws SQLException {
        String sql = "UPDATE complaints SET status = ? WHERE complaint_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, complaintId);
            ps.executeUpdate();
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM complaints WHERE status = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Complaint mapRow(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setComplaintId(rs.getInt("complaint_id"));
        c.setUserId(rs.getInt("user_id"));
        c.setCitizenName(rs.getString("citizen_name"));
        int binId = rs.getInt("bin_id");
        c.setBinId(rs.wasNull() ? null : binId);
        c.setBinLocation(rs.getString("bin_location"));
        c.setDescription(rs.getString("description"));
        c.setStatus(rs.getString("status"));
        return c;
    }
}
