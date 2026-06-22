/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kualicritic.dao;

/**
 *
 * @author user
 */
import com.kualicritic.dao.*;
import com.kualicritic.model.*;
import java.math.BigDecimal;
import java.util.List;

public class DaoIntegrationTest {

    static int pass = 0, fail = 0;

    static void check(String label, boolean condition) {
        if (condition) {
            pass++;
            System.out.println("PASS - " + label);
        } else {
            fail++;
            System.out.println("FAIL - " + label);
        }
    }

    public static void main(String[] args) throws Exception {
        UserDAO userDAO = new UserDAO();
        StallDAO stallDAO = new StallDAO();
        MenuItemDAO menuDAO = new MenuItemDAO();
        ReviewDAO reviewDAO = new ReviewDAO();

        // ---------- UserDAO ----------
        check("seed demo user exists", userDAO.findByEmail("demo@kualicritic.edu") != null);
        check("emailExists true for seeded", userDAO.emailExists("demo@kualicritic.edu"));
        check("emailExists false for unknown", !userDAO.emailExists("nobody@nowhere.com"));

        User newUser = new User();
        newUser.setFullName("Integration Tester");
        newUser.setStudentId("S9999");
        newUser.setEmail("tester@kualicritic.edu");
        newUser.setPassword("hashedpw123");
        boolean registered = userDAO.register(newUser);
        check("UserDAO.register inserts a row", registered);
        User fetched = userDAO.findByEmail("tester@kualicritic.edu");
        check("UserDAO.findByEmail returns the new user", fetched != null && "Integration Tester".equals(fetched.getFullName()));

        // ---------- StallDAO (CRUD) ----------
        Stall stall = new Stall();
        stall.setStallName("Test Stall CRUD");
        stall.setLocation("Block Z");
        stall.setCategory("Test");
        stall.setOperatingHours("24 hours");
        stall.setCreatedBy(fetched.getUserId());
        int stallId = stallDAO.create(stall);
        check("StallDAO.create returns generated id", stallId > 0);

        Stall fetchedStall = stallDAO.findById(stallId);
        check("StallDAO.findById retrieves created stall", fetchedStall != null && "Test Stall CRUD".equals(fetchedStall.getStallName()));

        List<Stall> allStalls = stallDAO.findAll();
        check("StallDAO.findAll includes new stall", allStalls.stream().anyMatch(s -> s.getStallId() == stallId));

        List<Stall> searchResults = stallDAO.search("Test Stall");
        check("StallDAO.search finds by keyword", searchResults.stream().anyMatch(s -> s.getStallId() == stallId));

        fetchedStall.setLocation("Block Z - Updated");
        boolean stallUpdated = stallDAO.update(fetchedStall);
        check("StallDAO.update succeeds", stallUpdated);
        check("StallDAO.update persisted", stallDAO.findById(stallId).getLocation().equals("Block Z - Updated"));

        check("StallDAO.nameExists true", stallDAO.nameExists("Test Stall CRUD"));

        // ---------- MenuItemDAO (CRUD) ----------
        MenuItem item = new MenuItem();
        item.setStallId(stallId);
        item.setItemName("Test Burger");
        item.setDescription("A burger for testing");
        item.setPrice(new BigDecimal("9.90"));
        item.setCategory("Fast food");
        item.setAvailability("Available");
        int itemId = menuDAO.create(item);
        check("MenuItemDAO.create returns generated id", itemId > 0);

        MenuItem fetchedItem = menuDAO.findById(itemId);
        check("MenuItemDAO.findById joins stall name", fetchedItem != null && "Test Stall CRUD".equals(fetchedItem.getStallName()));

        List<MenuItem> byStall = menuDAO.findByStall(stallId);
        check("MenuItemDAO.findByStall filters correctly", byStall.size() == 1 && byStall.get(0).getItemId() == itemId);

        fetchedItem.setPrice(new BigDecimal("12.50"));
        fetchedItem.setAvailability("Unavailable");
        boolean itemUpdated = menuDAO.update(fetchedItem);
        check("MenuItemDAO.update succeeds", itemUpdated);
        check("MenuItemDAO.update persisted new price", menuDAO.findById(itemId).getPrice().compareTo(new BigDecimal("12.50")) == 0);

        boolean toggled = menuDAO.updateAvailability(itemId, "Available");
        check("MenuItemDAO.updateAvailability succeeds", toggled);
        check("availability toggled back", "Available".equals(menuDAO.findById(itemId).getAvailability()));

        // ---------- ReviewDAO (CRUD) ----------
        Review review = new Review();
        review.setUserId(fetched.getUserId());
        review.setStallId(stallId);
        review.setItemId(itemId);
        review.setRating(5);
        review.setReviewText("Excellent test burger!");
        int reviewId = reviewDAO.create(review);
        check("ReviewDAO.create returns generated id", reviewId > 0);

        Review fetchedReview = reviewDAO.findById(reviewId);
        check("ReviewDAO.findById joins reviewer/stall/item names",
                fetchedReview != null
                && "Integration Tester".equals(fetchedReview.getReviewerName())
                && "Test Stall CRUD".equals(fetchedReview.getStallName())
                && "Test Burger".equals(fetchedReview.getItemName()));

        check("StallDAO.countReviewsForStall reflects new review", stallDAO.countReviewsForStall(stallId) == 1);
        check("MenuItemDAO.countReviewsForItem reflects new review", menuDAO.countReviewsForItem(itemId) == 1);

        List<Review> byStallReviews = reviewDAO.findByStall(stallId, null);
        check("ReviewDAO.findByStall returns review", byStallReviews.size() == 1);

        List<Review> highestSorted = reviewDAO.findAll("highest");
        check("ReviewDAO.findAll sort=highest returns rows ordered desc",
                highestSorted.size() >= 1 && highestSorted.get(0).getRating() >= highestSorted.get(highestSorted.size() - 1).getRating());

        fetchedReview.setRating(3);
        fetchedReview.setReviewText("Updated review text");
        boolean reviewUpdated = reviewDAO.update(fetchedReview);
        check("ReviewDAO.update (owner) succeeds", reviewUpdated);
        check("ReviewDAO.update persisted", reviewDAO.findById(reviewId).getRating() == 3);

        // Ownership check: wrong user cannot update/delete
        Review wrongOwnerAttempt = new Review();
        wrongOwnerAttempt.setReviewId(reviewId);
        wrongOwnerAttempt.setUserId(999999);
        wrongOwnerAttempt.setRating(1);
        wrongOwnerAttempt.setReviewText("hijack attempt");
        boolean wrongUpdateBlocked = !reviewDAO.update(wrongOwnerAttempt);
        check("ReviewDAO.update blocks non-owner", wrongUpdateBlocked);

        boolean wrongDeleteBlocked = !reviewDAO.delete(reviewId, 999999);
        check("ReviewDAO.delete blocks non-owner", wrongDeleteBlocked);

        // ---------- DELETE cascade cleanup ----------
        boolean reviewDeleted = reviewDAO.delete(reviewId, fetched.getUserId());
        check("ReviewDAO.delete (owner) succeeds", reviewDeleted);
        check("review no longer found after delete", reviewDAO.findById(reviewId) == null);

        boolean itemDeleted = menuDAO.delete(itemId);
        check("MenuItemDAO.delete succeeds", itemDeleted);
        check("item no longer found after delete", menuDAO.findById(itemId) == null);

        boolean stallDeleted = stallDAO.delete(stallId);
        check("StallDAO.delete succeeds", stallDeleted);
        check("stall no longer found after delete", stallDAO.findById(stallId) == null);

        System.out.println("\n==================================");
        System.out.println("RESULTS: " + pass + " passed, " + fail + " failed");
        System.out.println("==================================");
        if (fail > 0) {
            System.exit(1);
        }
    }
}
