package com.lifeline.controller;

import com.lifeline.model.Admin;
import com.lifeline.model.BloodGroup;
import com.lifeline.model.BloodInventory;
import com.lifeline.model.StockTransaction;
import com.lifeline.service.InventoryService;
import com.lifeline.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Controller managing Blood Inventory views, manual stock adjustments with audit logging,
 * low-stock threshold configuration, and stock transaction history.
 */
@WebServlet(name = "InventoryServlet", urlPatterns = {
        "/admin/inventory",
        "/admin/inventory/adjust",
        "/admin/inventory/threshold",
        "/admin/inventory/history"
})
public class InventoryServlet extends HttpServlet {

    private final InventoryService inventoryService = new InventoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/inventory/adjust" -> showAdjustForm(request, response);
            case "/admin/inventory/history" -> showHistory(request, response);
            case "/admin/inventory" -> showInventoryOverview(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/inventory/adjust" -> handleStockAdjustment(request, response);
            case "/admin/inventory/threshold" -> handleThresholdUpdate(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showInventoryOverview(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<BloodInventory> inventory = inventoryService.getAllInventory();
        request.setAttribute("inventory", inventory);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
        request.getRequestDispatcher("/WEB-INF/views/inventory/inventory-list.jsp").forward(request, response);
    }

    private void showAdjustForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String bloodGroup = request.getParameter("bloodGroup");
        if (bloodGroup != null && ValidationUtil.isValidBloodGroup(bloodGroup)) {
            request.setAttribute("selectedGroup", bloodGroup.trim());
            request.setAttribute("currentInventory", inventoryService.getInventoryByBloodGroup(bloodGroup.trim()));
        }

        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
        request.getRequestDispatcher("/WEB-INF/views/inventory/inventory-adjust.jsp").forward(request, response);
    }

    private void handleStockAdjustment(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String bloodGroup = ValidationUtil.clean(request.getParameter("bloodGroup"));
        String deltaType = ValidationUtil.clean(request.getParameter("deltaType")); // "ADD" or "REMOVE"
        String unitsStr = request.getParameter("units");
        String reason = ValidationUtil.clean(request.getParameter("reason"));

        HttpSession session = request.getSession(false);
        Admin admin = (session != null) ? (Admin) session.getAttribute("adminUser") : null;
        String performedBy = (admin != null) ? admin.getUsername() : "Admin";

        try {
            int units = Integer.parseInt(unitsStr);
            if (units <= 0) {
                throw new IllegalArgumentException("Units must be greater than zero.");
            }
            int delta = "REMOVE".equalsIgnoreCase(deltaType) ? -units : units;

            inventoryService.adjustStock(bloodGroup, delta, reason, performedBy);
            response.sendRedirect(request.getContextPath() + "/admin/inventory?success=adjusted");
        } catch (Exception e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("selectedGroup", bloodGroup);
            request.setAttribute("deltaType", deltaType);
            request.setAttribute("units", unitsStr);
            request.setAttribute("reason", reason);
            request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
            request.getRequestDispatcher("/WEB-INF/views/inventory/inventory-adjust.jsp").forward(request, response);
        }
    }

    private void handleThresholdUpdate(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String bloodGroup = request.getParameter("bloodGroup");
        String thresholdStr = request.getParameter("threshold");

        try {
            int threshold = Integer.parseInt(thresholdStr);
            inventoryService.updateLowStockThreshold(bloodGroup, threshold);
            response.sendRedirect(request.getContextPath() + "/admin/inventory?success=threshold_updated");
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/admin/inventory?error=" + e.getMessage());
        }
    }

    private void showHistory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String bloodGroup = request.getParameter("bloodGroup");
        String transactionType = request.getParameter("transactionType");

        int page = 1;
        try {
            String pageStr = request.getParameter("page");
            if (pageStr != null) page = Integer.parseInt(pageStr);
        } catch (NumberFormatException ignored) {}

        int pageSize = 15;
        int total = inventoryService.countStockHistory(bloodGroup, transactionType);
        int totalPages = (int) Math.ceil((double) total / pageSize);
        if (page > totalPages && totalPages > 0) page = totalPages;

        List<StockTransaction> transactions = inventoryService.getStockHistory(bloodGroup, transactionType, page, pageSize);

        request.setAttribute("transactions", transactions);
        request.setAttribute("totalTransactions", total);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("bloodGroup", bloodGroup);
        request.setAttribute("transactionType", transactionType);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());

        request.getRequestDispatcher("/WEB-INF/views/inventory/inventory-history.jsp").forward(request, response);
    }
}
