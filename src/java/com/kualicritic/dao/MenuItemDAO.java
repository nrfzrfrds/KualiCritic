/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kualicritic.dao;

/**
 *
 * @author user
 */
import com.kualicritic.model.MenuItem;
import com.kualicritic.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MenuItemDAO {

    private static final String JOIN_SELECT
            = "SELECT mi.*, s.stall_name FROM menu_items mi "
            + "JOIN stalls s ON mi.stall_id = s.stall_id ";

    /**
     * CREATE
     */
    public int create(MenuItem item) throws SQLException {
        String sql = "INSERT INTO menu_items (stall_id, item_name, description, price, category, availability) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getStallId());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getDescription());
            ps.setBigDecimal(4, item.getPrice());
            ps.setString(5, item.getCategory());
            ps.setString(6, item.getAvailability());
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
     * RETRIEVE all (joined with stall name)
     */
    public List<MenuItem> findAll() throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        String sql = JOIN_SELECT + "ORDER BY mi.item_id DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapRow(rs));
            }
        }
        return items;
    }

    /**
     * RETRIEVE filtered by stall
     */
    public List<MenuItem> findByStall(int stallId) throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        String sql = JOIN_SELECT + "WHERE mi.stall_id = ? ORDER BY mi.item_id DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stallId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    /**
     * RETRIEVE one
     */
    public MenuItem findById(int itemId) throws SQLException {
        String sql = JOIN_SELECT + "WHERE mi.item_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * UPDATE (full edit)
     */
    public boolean update(MenuItem item) throws SQLException {
        String sql = "UPDATE menu_items SET stall_id = ?, item_name = ?, description = ?, price = ?, "
                + "category = ?, availability = ? WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getStallId());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getDescription());
            ps.setBigDecimal(4, item.getPrice());
            ps.setString(5, item.getCategory());
            ps.setString(6, item.getAvailability());
            ps.setInt(7, item.getItemId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * UPDATE (quick availability toggle - SubFlow SF-2)
     */
    public boolean updateAvailability(int itemId, String availability) throws SQLException {
        String sql = "UPDATE menu_items SET availability = ? WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, availability);
            ps.setInt(2, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * DELETE
     */
    public boolean delete(int itemId) throws SQLException {
        String sql = "DELETE FROM menu_items WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countReviewsForItem(int itemId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reviews WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private MenuItem mapRow(ResultSet rs) throws SQLException {
        MenuItem m = new MenuItem();
        m.setItemId(rs.getInt("item_id"));
        m.setStallId(rs.getInt("stall_id"));
        m.setStallName(rs.getString("stall_name"));
        m.setItemName(rs.getString("item_name"));
        m.setDescription(rs.getString("description"));
        BigDecimal price = rs.getBigDecimal("price");
        m.setPrice(price);
        m.setCategory(rs.getString("category"));
        m.setAvailability(rs.getString("availability"));
        m.setCreatedAt(rs.getTimestamp("created_at"));
        return m;
    }
}
