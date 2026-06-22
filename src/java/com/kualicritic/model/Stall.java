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

public class Stall implements Serializable {

    private int stallId;
    private String stallName;
    private String location;
    private String category;
    private String operatingHours;
    private int createdBy;
    private Timestamp createdAt;

    public Stall() {
    }

    public Stall(int stallId, String stallName, String location, String category,
            String operatingHours, int createdBy, Timestamp createdAt) {
        this.stallId = stallId;
        this.stallName = stallName;
        this.location = location;
        this.category = category;
        this.operatingHours = operatingHours;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public int getStallId() {
        return stallId;
    }

    public void setStallId(int stallId) {
        this.stallId = stallId;
    }

    public String getStallName() {
        return stallName;
    }

    public void setStallName(String stallName) {
        this.stallName = stallName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
