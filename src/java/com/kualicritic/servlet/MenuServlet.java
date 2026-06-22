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
import com.kualicritic.dao.StallDAO;
import com.kualicritic.model.MenuItem;
import com.kualicritic.model.Stall;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author user
 */
public class MenuServlet extends HttpServlet {

    private final MenuItemDAO menuDAO = new MenuItemDAO();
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
                case "toggle":
                    handleToggleAvailability(request, response);
                    break;
                case "filter":
                    handleFilterByStall(request, response);
                    break;
                default:
                    handleList(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in Menu Management", e);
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
            throw new ServletException("Database error in Menu Management", e);
        }
    }

    /**
     * Loads the stall dropdown list shared by add/edit forms
     */
    private void loadStallOptions(HttpServletRequest request) throws SQLException {
        List<Stall> stalls = stallDAO.findAll();
        request.setAttribute("stallOptions", stalls);
    }

    /**
     * READ - list all menu items (Normal Flow step 2)
     */
    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        List<MenuItem> items = menuDAO.findAll();
        request.setAttribute("items", items);
        loadStallOptions(request);
        request.getRequestDispatcher("menu.jsp").forward(request, response);
    }

    /**
     * SubFlow SF-1 - filter menu items by stall
     */
    private void handleFilterByStall(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String stallIdParam = request.getParameter("stallId");
        List<MenuItem> items;
        if (stallIdParam == null || stallIdParam.trim().isEmpty()) {
            items = menuDAO.findAll();
        } else {
            items = menuDAO.findByStall(Integer.parseInt(stallIdParam));
            request.setAttribute("selectedStallId", Integer.parseInt(stallIdParam));
        }
        request.setAttribute("items", items);
        loadStallOptions(request);
        request.getRequestDispatcher("menu.jsp").forward(request, response);
    }

    /**
     * CREATE - Normal Flow steps 3-5, Alternate A1/A2/A3
     */
    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        // A1 - no stall exists yet
        if (stallDAO.findAll().isEmpty()) {
            request.setAttribute("error", "No stalls available. Please add a stall first.");
            handleList(request, response);
            return;
        }

        String stallIdParam = request.getParameter("stallId");
        String itemName = trim(request.getParameter("itemName"));
        String description = trim(request.getParameter("description"));
        String priceParam = request.getParameter("price");
        String category = trim(request.getParameter("category"));
        String availability = request.getParameter("availability");

        // A3 - empty required fields
        if (isEmpty(stallIdParam) || isEmpty(itemName) || isEmpty(priceParam) || isEmpty(category)) {
            request.setAttribute("error", "Stall, item name, price and category are required.");
            handleList(request, response);
            return;
        }

        // A2 - invalid price
        BigDecimal price = parsePrice(priceParam);
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            request.setAttribute("error", "Price must be a valid, non-negative number.");
            handleList(request, response);
            return;
        }

        MenuItem item = new MenuItem();
        item.setStallId(Integer.parseInt(stallIdParam));
        item.setItemName(itemName);
        item.setDescription(description);
        item.setPrice(price);
        item.setCategory(category);
        item.setAvailability(availability == null ? "Available" : availability);

        menuDAO.create(item);
        request.setAttribute("success", "Menu item added successfully.");
        handleList(request, response);
    }

    /**
     * Show edit form pre-filled with the selected item's data
     */
    private void handleEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int itemId = Integer.parseInt(request.getParameter("id"));
        MenuItem item = menuDAO.findById(itemId);
        List<MenuItem> items = menuDAO.findAll();
        request.setAttribute("editItem", item);
        request.setAttribute("items", items);
        loadStallOptions(request);
        request.getRequestDispatcher("menu.jsp").forward(request, response);
    }

    /**
     * UPDATE - Normal Flow steps 6-7, Alternate A2/A3
     */
    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int itemId = Integer.parseInt(request.getParameter("itemId"));
        String stallIdParam = request.getParameter("stallId");
        String itemName = trim(request.getParameter("itemName"));
        String description = trim(request.getParameter("description"));
        String priceParam = request.getParameter("price");
        String category = trim(request.getParameter("category"));
        String availability = request.getParameter("availability");

        if (isEmpty(stallIdParam) || isEmpty(itemName) || isEmpty(priceParam) || isEmpty(category)) {
            request.setAttribute("error", "Stall, item name, price and category are required.");
            handleList(request, response);
            return;
        }

        BigDecimal price = parsePrice(priceParam);
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            request.setAttribute("error", "Price must be a valid, non-negative number.");
            handleList(request, response);
            return;
        }

        MenuItem item = new MenuItem();
        item.setItemId(itemId);
        item.setStallId(Integer.parseInt(stallIdParam));
        item.setItemName(itemName);
        item.setDescription(description);
        item.setPrice(price);
        item.setCategory(category);
        item.setAvailability(availability == null ? "Available" : availability);

        menuDAO.update(item);
        request.setAttribute("success", "Menu item updated successfully.");
        handleList(request, response);
    }

    /**
     * SubFlow SF-2 - quick availability toggle without a full edit
     */
    private void handleToggleAvailability(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int itemId = Integer.parseInt(request.getParameter("id"));
        MenuItem item = menuDAO.findById(itemId);
        if (item != null) {
            String newStatus = "Available".equals(item.getAvailability()) ? "Unavailable" : "Available";
            menuDAO.updateAvailability(itemId, newStatus);
        }
        handleList(request, response);
    }

    /**
     * DELETE - Normal Flow steps 8-9, Alternate A4 (warn if reviews exist)
     */
    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int itemId = Integer.parseInt(request.getParameter("id"));
        boolean confirmed = "true".equals(request.getParameter("confirmed"));

        int reviewCount = menuDAO.countReviewsForItem(itemId);

        // A4 - item has existing reviews
        if (reviewCount > 0 && !confirmed) {
            request.setAttribute("warning",
                    "This menu item has " + reviewCount + " review(s) linked to it. Deleting it will remove them too.");
            request.setAttribute("pendingDeleteId", itemId);
            handleList(request, response);
            return;
        }

        menuDAO.delete(itemId);
        request.setAttribute("success", "Menu item deleted successfully.");
        handleList(request, response);
    }

    private BigDecimal parsePrice(String priceParam) {
        try {
            return new BigDecimal(priceParam.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }
}
