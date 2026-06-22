/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.kualicritic.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.kualicritic.dao.MenuItemDAO;
import com.kualicritic.dao.ReviewDAO;
import com.kualicritic.dao.StallDAO;
import com.kualicritic.model.MenuItem;
import com.kualicritic.model.Review;
import com.kualicritic.model.Stall;
import com.kualicritic.model.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author user
 */
public class ReviewServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final StallDAO stallDAO = new StallDAO();
    private final MenuItemDAO menuDAO = new MenuItemDAO();

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            switch (action) {
                case "edit":
                    handleEditForm(request, response);
                    break;
                case "delete":
                    handleDelete(request, response);
                    break;
                case "filter":
                    handleFilterAndSort(request, response);
                    break;
                default:
                    handleList(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in Review Management", e);
        }
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        try {
            if ("update".equals(action)) {
                handleUpdate(request, response);
            } else {
                handleCreate(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in Review Management", e);
        }
    }

    /**
     * Loads stall/menu-item dropdown options shared by the write-review form
     */
    private void loadFormOptions(HttpServletRequest request) throws SQLException {
        List<Stall> stalls = stallDAO.findAll();
        List<MenuItem> menuItems = menuDAO.findAll();
        request.setAttribute("stallOptions", stalls);
        request.setAttribute("menuItemOptions", menuItems);
    }

    /**
     * READ - list all reviews (Normal Flow step 2)
     */
    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        List<Review> reviews = reviewDAO.findAll(null);
        request.setAttribute("reviews", reviews);
        loadFormOptions(request);
        request.getRequestDispatcher("reviews.jsp").forward(request, response);
    }

    /**
     * SubFlow SF-1 (filter by stall) + SF-2 (sort by rating)
     */
    private void handleFilterAndSort(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String stallIdParam = request.getParameter("stallId");
        String sortOrder = request.getParameter("sort");

        List<Review> reviews;
        if (stallIdParam != null && !stallIdParam.trim().isEmpty()) {
            int stallId = Integer.parseInt(stallIdParam);
            reviews = reviewDAO.findByStall(stallId, sortOrder);
            request.setAttribute("selectedStallId", stallId);
        } else {
            reviews = reviewDAO.findAll(sortOrder);
        }

        request.setAttribute("reviews", reviews);
        request.setAttribute("selectedSort", sortOrder);
        loadFormOptions(request);
        request.getRequestDispatcher("reviews.jsp").forward(request, response);
    }

    /**
     * CREATE - Normal Flow steps 3-5, Alternate A1/A2
     */
    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String stallIdParam = request.getParameter("stallId");
        String itemIdParam = request.getParameter("itemId");
        String ratingParam = request.getParameter("rating");
        String reviewText = trim(request.getParameter("reviewText"));

        // A1 - no rating selected
        if (isEmpty(ratingParam)) {
            request.setAttribute("error", "Please provide a rating.");
            handleList(request, response);
            return;
        }

        // A2 - empty review text
        if (isEmpty(reviewText)) {
            request.setAttribute("error", "Review text cannot be empty.");
            handleList(request, response);
            return;
        }

        if (isEmpty(stallIdParam)) {
            request.setAttribute("error", "Please select a stall to review.");
            handleList(request, response);
            return;
        }

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        Review review = new Review();
        review.setUserId(currentUser.getUserId());
        review.setStallId(Integer.parseInt(stallIdParam));
        review.setItemId(isEmpty(itemIdParam) ? null : Integer.parseInt(itemIdParam));
        review.setRating(Integer.parseInt(ratingParam));
        review.setReviewText(reviewText);

        reviewDAO.create(review);
        request.setAttribute("success", "Review submitted successfully.");
        handleList(request, response);
    }

    /**
     * Show edit form pre-filled with the selected review's data (owner only)
     */
    private void handleEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int reviewId = Integer.parseInt(request.getParameter("id"));
        Review review = reviewDAO.findById(reviewId);

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        // A3 - student attempts to edit another student's review
        if (review == null || review.getUserId() != currentUser.getUserId()) {
            request.setAttribute("error", "You can only edit your own reviews.");
            handleList(request, response);
            return;
        }

        List<Review> reviews = reviewDAO.findAll(null);
        request.setAttribute("editReview", review);
        request.setAttribute("reviews", reviews);
        loadFormOptions(request);
        request.getRequestDispatcher("reviews.jsp").forward(request, response);
    }

    /**
     * UPDATE - Normal Flow steps 6-7, Alternate A1/A2/A3
     */
    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int reviewId = Integer.parseInt(request.getParameter("reviewId"));
        String ratingParam = request.getParameter("rating");
        String reviewText = trim(request.getParameter("reviewText"));

        if (isEmpty(ratingParam)) {
            request.setAttribute("error", "Please provide a rating.");
            handleList(request, response);
            return;
        }
        if (isEmpty(reviewText)) {
            request.setAttribute("error", "Review text cannot be empty.");
            handleList(request, response);
            return;
        }

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        Review existing = reviewDAO.findById(reviewId);
        // A3 - ownership check
        if (existing == null || existing.getUserId() != currentUser.getUserId()) {
            request.setAttribute("error", "You can only edit your own reviews.");
            handleList(request, response);
            return;
        }

        Review review = new Review();
        review.setReviewId(reviewId);
        review.setUserId(currentUser.getUserId());
        review.setRating(Integer.parseInt(ratingParam));
        review.setReviewText(reviewText);

        reviewDAO.update(review);
        request.setAttribute("success", "Review updated successfully.");
        handleList(request, response);
    }

    /**
     * DELETE - Normal Flow steps 8-9, owner-only
     */
    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int reviewId = Integer.parseInt(request.getParameter("id"));

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        boolean deleted = reviewDAO.delete(reviewId, currentUser.getUserId());
        if (deleted) {
            request.setAttribute("success", "Review deleted successfully.");
        } else {
            request.setAttribute("error", "You can only delete your own reviews.");
        }
        handleList(request, response);
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }
}
