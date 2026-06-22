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

import com.kualicritic.dao.UserDAO;
import com.kualicritic.model.User;
import com.kualicritic.util.PasswordUtil;

import java.sql.SQLException;
import javax.servlet.annotation.WebServlet;

/**
 *
 * @author user
 */
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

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
        request.getRequestDispatcher("register.jsp").forward(request, response);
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

        String fullName = trim(request.getParameter("fullName"));
        String studentId = trim(request.getParameter("studentId"));
        String email = trim(request.getParameter("email"));
        String password = request.getParameter("password");

        // A3 - empty required fields
        if (isEmpty(fullName) || isEmpty(studentId) || isEmpty(email) || isEmpty(password)) {
            request.setAttribute("error", "All fields are required.");
            forwardBack(request, response, fullName, studentId, email);
            return;
        }

        try {
            // A2 - duplicate email / student ID
            if (userDAO.emailExists(email)) {
                request.setAttribute("error", "Email already registered.");
                forwardBack(request, response, fullName, studentId, email);
                return;
            }
            if (userDAO.studentIdExists(studentId)) {
                request.setAttribute("error", "Student ID already registered.");
                forwardBack(request, response, fullName, studentId, email);
                return;
            }

            User user = new User();
            user.setFullName(fullName);
            user.setStudentId(studentId);
            user.setEmail(email);
            user.setPassword(PasswordUtil.hash(password));

            userDAO.register(user);

            request.setAttribute("success", "Registration successful! Please log in.");
            request.getRequestDispatcher("login.jsp").forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Database error during registration", e);
        }
    }

    private void forwardBack(HttpServletRequest request, HttpServletResponse response,
            String fullName, String studentId, String email)
            throws ServletException, IOException {
        request.setAttribute("fullName", fullName);
        request.setAttribute("studentId", studentId);
        request.setAttribute("email", email);
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }
}
