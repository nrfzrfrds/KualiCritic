/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kualicritic.dao;

/**
 *
 * @author user
 */
import com.kualicritic.model.Stall;
import com.kualicritic.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StallDAO {

    /**
     * CREATE
     */
    public int create(Stall stall) throws SQLException {
        String sql = "INSERT INTO stalls (stall_name, location, category, operating_hours, created_by) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, stall.getStallName());
            ps.setString(2, stall.getLocation());
            ps.setString(3, stall.getCategory());
            ps.setString(4, stall.getOperatingHours());
            ps.setInt(5, stall.getCreatedBy());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    /**
     * RETRIEVE all, newest first
     */
    public List<Stall> findAll() throws SQLException {
        List<Stall> stalls = new ArrayList<>();
        String sql = "SELECT * FROM stalls ORDER BY stall_id DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stalls.add(mapRow(rs));
            }
        }
        return stalls;
    }

    /**
     * RETRIEVE with optional keyword search (name, location or category)
     */
    public List<Stall> search(String keyword) throws SQLException {
        List<Stall> stalls = new ArrayList<>();
        String sql = "SELECT * FROM stalls WHERE stall_name LIKE ? OR location LIKE ? OR category LIKE ? "
                + "ORDER BY stall_id DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stalls.add(mapRow(rs));
                }
            }
        }
        return stalls;
    }

    /**
     * RETRIEVE one
     */
    public Stall findById(int stallId) throws SQLException {
        String sql = "SELECT * FROM stalls WHERE stall_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stallId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean nameExists(String stallName) throws SQLException {
        String sql = "SELECT stall_id FROM stalls WHERE stall_name = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stallName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * UPDATE
     */
    public boolean update(Stall stall) throws SQLException {
        String sql = "UPDATE stalls SET stall_name = ?, location = ?, category = ?, operating_hours = ? "
                + "WHERE stall_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stall.getStallName());
            ps.setString(2, stall.getLocation());
            ps.setString(3, stall.getCategory());
            ps.setString(4, stall.getOperatingHours());
            ps.setInt(5, stall.getStallId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * DELETE
     */
    public boolean delete(int stallId) throws SQLException {
        String sql = "DELETE FROM stalls WHERE stall_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stallId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Used to warn before deleting a stall that already has reviews
     */
    public int countReviewsForStall(int stallId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reviews WHERE stall_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stallId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private Stall mapRow(ResultSet rs) throws SQLException {
        Stall s = new Stall();
        s.setStallId(rs.getInt("stall_id"));
        s.setStallName(rs.getString("stall_name"));
        s.setLocation(rs.getString("location"));
        s.setCategory(rs.getString("category"));
        s.setOperatingHours(rs.getString("operating_hours"));
        s.setCreatedBy(rs.getInt("created_by"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
}
