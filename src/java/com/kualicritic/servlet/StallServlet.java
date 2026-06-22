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

import com.kualicritic.dao.StallDAO;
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
public class StallServlet extends HttpServlet {

    private final StallDAO stallDAO = new StallDAO();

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
                case "search":
                    handleSearch(request, response);
                    break;
                default:
                    handleList(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in Stall Management", e);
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
            throw new ServletException("Database error in Stall Management", e);
        }
    }

    /**
     * READ - list all stalls (Normal Flow step 2)
     */
    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        List<Stall> stalls = stallDAO.findAll();
        request.setAttribute("stalls", stalls);
        request.getRequestDispatcher("stalls.jsp").forward(request, response);
    }

    /**
     * SubFlow SF-1 - keyword search across name/location/category
     */
    private void handleSearch(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String keyword = request.getParameter("keyword");
        List<Stall> stalls = (keyword == null || keyword.trim().isEmpty())
                ? stallDAO.findAll() : stallDAO.search(keyword.trim());
        request.setAttribute("stalls", stalls);
        request.setAttribute("keyword", keyword);
        request.getRequestDispatcher("stalls.jsp").forward(request, response);
    }

    /**
     * CREATE - Normal Flow steps 3-4, Alternate A1/A2
     */
    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String name = trim(request.getParameter("stallName"));
        String location = trim(request.getParameter("location"));
        String category = trim(request.getParameter("category"));
        String hours = trim(request.getParameter("operatingHours"));

        // A2 - empty required fields
        if (isEmpty(name) || isEmpty(location) || isEmpty(category) || isEmpty(hours)) {
            request.setAttribute("error", "All fields are required.");
            handleList(request, response);
            return;
        }

        // A1 - duplicate stall name
        if (stallDAO.nameExists(name)) {
            request.setAttribute("error", "Stall already exists.");
            handleList(request, response);
            return;
        }

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        Stall stall = new Stall();
        stall.setStallName(name);
        stall.setLocation(location);
        stall.setCategory(category);
        stall.setOperatingHours(hours);
        stall.setCreatedBy(currentUser.getUserId());

        stallDAO.create(stall);
        request.setAttribute("success", "Stall added successfully.");
        handleList(request, response);
    }

    /**
     * Show edit form pre-filled with the selected stall's data
     */
    private void handleEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int stallId = Integer.parseInt(request.getParameter("id"));
        Stall stall = stallDAO.findById(stallId);
        List<Stall> stalls = stallDAO.findAll();
        request.setAttribute("editStall", stall);
        request.setAttribute("stalls", stalls);
        request.getRequestDispatcher("stalls.jsp").forward(request, response);
    }

    /**
     * UPDATE - Normal Flow steps 6-7, Alternate A2
     */
    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int stallId = Integer.parseInt(request.getParameter("stallId"));
        String name = trim(request.getParameter("stallName"));
        String location = trim(request.getParameter("location"));
        String category = trim(request.getParameter("category"));
        String hours = trim(request.getParameter("operatingHours"));

        if (isEmpty(name) || isEmpty(location) || isEmpty(category) || isEmpty(hours)) {
            request.setAttribute("error", "All fields are required.");
            handleList(request, response);
            return;
        }

        Stall stall = new Stall();
        stall.setStallId(stallId);
        stall.setStallName(name);
        stall.setLocation(location);
        stall.setCategory(category);
        stall.setOperatingHours(hours);

        stallDAO.update(stall);
        request.setAttribute("success", "Stall updated successfully.");
        handleList(request, response);
    }

    /**
     * DELETE - Normal Flow steps 8-9, Alternate A3 (warn if reviews exist)
     */
    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int stallId = Integer.parseInt(request.getParameter("id"));
        boolean confirmed = "true".equals(request.getParameter("confirmed"));

        int reviewCount = stallDAO.countReviewsForStall(stallId);

        // A3 - stall has existing reviews, ask for confirmation first
        if (reviewCount > 0 && !confirmed) {
            request.setAttribute("warning",
                    "This stall has " + reviewCount + " review(s) and menu items linked to it. "
                    + "Deleting it will remove them too.");
            request.setAttribute("pendingDeleteId", stallId);
            handleList(request, response);
            return;
        }

        stallDAO.delete(stallId);
        request.setAttribute("success", "Stall deleted successfully.");
        handleList(request, response);
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }
}
