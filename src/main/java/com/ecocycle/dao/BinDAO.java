package com.ecocycle.dao;

import com.ecocycle.db.DBConnection;
import com.ecocycle.model.Bin;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access for the bins table (admin master data).
 */
public class BinDAO {

    public List<Bin> findAll() throws SQLException {
        String sql = "SELECT * FROM bins ORDER BY bin_id";
        List<Bin> bins = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                bins.add(mapRow(rs));
            }
        }
        return bins;
    }

    public void insert(Bin bin) throws SQLException {
        String sql = "INSERT INTO bins (location, area, capacity_liters, status) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bin.getLocation());
            ps.setString(2, bin.getArea());
            ps.setInt(3, bin.getCapacityLiters());
            ps.setString(4, bin.getStatus());
            ps.executeUpdate();
        }
    }

    public void update(Bin bin) throws SQLException {
        String sql = "UPDATE bins SET location = ?, area = ?, capacity_liters = ?, status = ? WHERE bin_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bin.getLocation());
            ps.setString(2, bin.getArea());
            ps.setInt(3, bin.getCapacityLiters());
            ps.setString(4, bin.getStatus());
            ps.setInt(5, bin.getBinId());
            ps.executeUpdate();
        }
    }

    public void delete(int binId) throws SQLException {
        String sql = "DELETE FROM bins WHERE bin_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, binId);
            ps.executeUpdate();
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM bins";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Bin mapRow(ResultSet rs) throws SQLException {
        Bin b = new Bin();
        b.setBinId(rs.getInt("bin_id"));
        b.setLocation(rs.getString("location"));
        b.setArea(rs.getString("area"));
        b.setCapacityLiters(rs.getInt("capacity_liters"));
        b.setStatus(rs.getString("status"));
        return b;
    }
}
