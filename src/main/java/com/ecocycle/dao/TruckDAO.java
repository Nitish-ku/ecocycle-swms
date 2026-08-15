package com.ecocycle.dao;

import com.ecocycle.db.DBConnection;
import com.ecocycle.model.Truck;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access for the trucks table (admin fleet management).
 */
public class TruckDAO {

    public List<Truck> findAll() throws SQLException {
        String sql = "SELECT * FROM trucks ORDER BY truck_id";
        List<Truck> trucks = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                trucks.add(mapRow(rs));
            }
        }
        return trucks;
    }

    public List<Truck> findAvailable() throws SQLException {
        String sql = "SELECT * FROM trucks WHERE status = 'AVAILABLE' ORDER BY truck_id";
        List<Truck> trucks = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                trucks.add(mapRow(rs));
            }
        }
        return trucks;
    }

    public void insert(Truck truck) throws SQLException {
        String sql = "INSERT INTO trucks (plate_number, driver_name, capacity_kg, status) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, truck.getPlateNumber());
            ps.setString(2, truck.getDriverName());
            ps.setInt(3, truck.getCapacityKg());
            ps.setString(4, truck.getStatus());
            ps.executeUpdate();
        }
    }

    public void update(Truck truck) throws SQLException {
        String sql = "UPDATE trucks SET plate_number = ?, driver_name = ?, capacity_kg = ?, status = ? WHERE truck_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, truck.getPlateNumber());
            ps.setString(2, truck.getDriverName());
            ps.setInt(3, truck.getCapacityKg());
            ps.setString(4, truck.getStatus());
            ps.setInt(5, truck.getTruckId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int truckId, String status) throws SQLException {
        String sql = "UPDATE trucks SET status = ? WHERE truck_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, truckId);
            ps.executeUpdate();
        }
    }

    public void delete(int truckId) throws SQLException {
        String sql = "DELETE FROM trucks WHERE truck_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, truckId);
            ps.executeUpdate();
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM trucks";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Truck mapRow(ResultSet rs) throws SQLException {
        Truck t = new Truck();
        t.setTruckId(rs.getInt("truck_id"));
        t.setPlateNumber(rs.getString("plate_number"));
        t.setDriverName(rs.getString("driver_name"));
        t.setCapacityKg(rs.getInt("capacity_kg"));
        t.setStatus(rs.getString("status"));
        return t;
    }
}
