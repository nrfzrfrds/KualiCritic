/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kualicritic.dao;

/**
 *
 * @author user
 */
import com.kualicritic.model.Review;
import com.kualicritic.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    private static final String JOIN_SELECT
            = "SELECT r.*, u.full_name AS reviewer_name, s.stall_name, mi.item_name "
            + "FROM reviews r "
            + "JOIN users u ON r.user_id = u.user_id "
            + "JOIN stalls s ON r.stall_id = s.stall_id "
            + "LEFT JOIN menu_items mi ON r.item_id = mi.item_id ";

    /**
     * CREATE
     */
    public int create(Review review) throws SQLException {
        String sql = "INSERT INTO reviews (user_id, stall_id, item_id, rating, review_text) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, review.getUserId());
            ps.setInt(2, review.getStallId());
            if (review.getItemId() != null) {
                ps.setInt(3, review.getItemId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, review.getRating());
            ps.setString(5, review.getReviewText());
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
     * RETRIEVE all, optional sort by rating
     */
    public List<Review> findAll(String sortOrder) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        String orderClause = "ORDER BY r.created_at DESC";
        if ("highest".equals(sortOrder)) {
            orderClause = "ORDER BY r.rating DESC, r.created_at DESC";
        } else if ("lowest".equals(sortOrder)) {
            orderClause = "ORDER BY r.rating ASC, r.created_at DESC";
        }
        String sql = JOIN_SELECT + orderClause;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reviews.add(mapRow(rs));
            }
        }
        return reviews;
    }

    /**
     * RETRIEVE filtered by stall
     */
    public List<Review> findByStall(int stallId, String sortOrder) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        String orderClause = "ORDER BY r.created_at DESC";
        if ("highest".equals(sortOrder)) {
            orderClause = "ORDER BY r.rating DESC, r.created_at DESC";
        } else if ("lowest".equals(sortOrder)) {
            orderClause = "ORDER BY r.rating ASC, r.created_at DESC";
        }
        String sql = JOIN_SELECT + "WHERE r.stall_id = ? " + orderClause;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stallId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapRow(rs));
                }
            }
        }
        return reviews;
    }

    /**
     * RETRIEVE one
     */
    public Review findById(int reviewId) throws SQLException {
        String sql = JOIN_SELECT + "WHERE r.review_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * UPDATE - only the rating/text are editable by the review's owner
     */
    public boolean update(Review review) throws SQLException {
        String sql = "UPDATE reviews SET rating = ?, review_text = ? WHERE review_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, review.getRating());
            ps.setString(2, review.getReviewText());
            ps.setInt(3, review.getReviewId());
            ps.setInt(4, review.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * DELETE - only the review's owner may delete it
     */
    public boolean delete(int reviewId, int userId) throws SQLException {
        String sql = "DELETE FROM reviews WHERE review_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setReviewId(rs.getInt("review_id"));
        r.setUserId(rs.getInt("user_id"));
        r.setReviewerName(rs.getString("reviewer_name"));
        r.setStallId(rs.getInt("stall_id"));
        r.setStallName(rs.getString("stall_name"));
        int itemId = rs.getInt("item_id");
        r.setItemId(rs.wasNull() ? null : itemId);
        r.setItemName(rs.getString("item_name"));
        r.setRating(rs.getInt("rating"));
        r.setReviewText(rs.getString("review_text"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        return r;
    }
}
