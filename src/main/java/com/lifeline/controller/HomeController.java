package com.lifeline.controller;

import com.lifeline.model.BloodInventory;
import com.lifeline.service.InventoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Controller handling public-facing website pages:
 * Home, About, Blood Availability, Donation Process, and Contact.
 */
@WebServlet(name = "HomeController", urlPatterns = {"", "/home", "/about", "/availability", "/donate", "/contact"})
public class HomeController extends HttpServlet {

    private final InventoryService inventoryService = new InventoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        if (path == null || path.isEmpty() || "/".equals(path) || "/home".equalsIgnoreCase(path)) {
            // Load live blood availability summary for all 8 blood groups
            List<BloodInventory> inventory = inventoryService.getAllInventory();
            request.setAttribute("inventory", inventory);
            request.getRequestDispatcher("/WEB-INF/views/public/home.jsp").forward(request, response);
        }  else if ("/availability".equalsIgnoreCase(path)) {
            List<BloodInventory> inventory = inventoryService.getAllInventory();
            request.setAttribute("inventory", inventory);
            request.getRequestDispatcher("/WEB-INF/views/public/availability.jsp").forward(request, response);
        } else if ("/donate".equalsIgnoreCase(path)) {
            request.getRequestDispatcher("/WEB-INF/views/public/donate.jsp").forward(request, response);
        } else if ("/contact".equalsIgnoreCase(path)) {
            request.getRequestDispatcher("/WEB-INF/views/public/contact.jsp").forward(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
