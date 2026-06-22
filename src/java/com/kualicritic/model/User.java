/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kualicritic.model;

/**
 *
 * @author user
 */
import java.io.Serializable;
import java.sql.Timestamp;

public class User implements Serializable {

    private int userId;
    private String fullName;
    private String studentId;
    private String email;
    private String password; // hashed
    private Timestamp createdAt;

    public User() {
    }

    public User(int userId, String fullName, String studentId, String email,
            String password, Timestamp createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.studentId = studentId;
        this.email = email;
        this.password = password;
        this.createdAt = createdAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
