package com.lifeline.controller;

import com.lifeline.model.Admin;
import com.lifeline.model.BloodGroup;
import com.lifeline.model.BloodInventory;
import com.lifeline.model.BloodIssue;
import com.lifeline.model.BloodRequest;
import com.lifeline.model.Recipient;
import com.lifeline.service.BloodRequestService;
import com.lifeline.service.InventoryService;
import com.lifeline.service.RecipientService;
import com.lifeline.util.DateUtil;
import com.lifeline.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller managing Blood Requests, approvals, rejections, and blood unit issuance.
 */
@WebServlet(name = "BloodRequestServlet", urlPatterns = {
        "/admin/requests",
        "/admin/requests/new",
        "/admin/requests/view",
        "/admin/requests/process",
        "/admin/requests/issue"
})
public class BloodRequestServlet extends HttpServlet {

    private final BloodRequestService requestService = new BloodRequestService();
    private final RecipientService recipientService = new RecipientService();
    private final InventoryService inventoryService = new InventoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/requests/new" -> showNewForm(request, response);
            case "/admin/requests/view" -> viewRequest(request, response);
            case "/admin/requests" -> listRequests(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/requests/new" -> createRequest(request, response);
            case "/admin/requests/process" -> processRequestStatus(request, response);
            case "/admin/requests/issue" -> issueBlood(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listRequests(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String search = request.getParameter("search");
        String bloodGroup = request.getParameter("bloodGroup");
        String status = request.getParameter("status");
        String priority = request.getParameter("priority");

        int page = 1;
        try {
            String pageStr = request.getParameter("page");
            if (pageStr != null) page = Integer.parseInt(pageStr);
        } catch (NumberFormatException ignored) {}

        int pageSize = 10;
        int totalRequests = requestService.countRequests(search, bloodGroup, status, priority);
        int totalPages = (int) Math.ceil((double) totalRequests / pageSize);
        if (page > totalPages && totalPages > 0) page = totalPages;

        List<BloodRequest> requests = requestService.listRequests(search, bloodGroup, status, priority, page, pageSize);

        request.setAttribute("requests", requests);
        request.setAttribute("totalRequests", totalRequests);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("search", search);
        request.setAttribute("bloodGroup", bloodGroup);
        request.setAttribute("status", status);
        request.setAttribute("priority", priority);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());

        request.getRequestDispatcher("/WEB-INF/views/requests/request-list.jsp").forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String recipientIdParam = request.getParameter("recipientId");
        if (recipientIdParam != null) {
            try {
                int recipientId = Integer.parseInt(recipientIdParam);
                Recipient recipient = recipientService.getRecipientById(recipientId);
                if (recipient != null) {
                    request.setAttribute("selectedRecipient", recipient);
                }
            } catch (NumberFormatException ignored) {}
        }

        List<Recipient> recipients = recipientService.listRecipients(null, null, "ACTIVE", 1, 100);
        request.setAttribute("recipients", recipients);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
        request.setAttribute("todayDate", LocalDate.now().toString());

        request.getRequestDispatcher("/WEB-INF/views/requests/request-form.jsp").forward(request, response);
    }

    private void createRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String recipientIdStr = request.getParameter("recipientId");
        String bloodGroup = ValidationUtil.clean(request.getParameter("bloodGroup"));
        String unitsStr = request.getParameter("unitsRequested");
        String priority = ValidationUtil.clean(request.getParameter("priority"));
        String hospitalName = ValidationUtil.clean(request.getParameter("hospitalName"));
        String requestDateStr = request.getParameter("requestDate");
        String notes = ValidationUtil.clean(request.getParameter("notes"));

        BloodRequest req = new BloodRequest();
        try {
            int recipientId = Integer.parseInt(recipientIdStr);
            req.setRecipientId(recipientId);
            req.setBloodGroup(bloodGroup);
            req.setUnitsRequested(Integer.parseInt(unitsStr));
            req.setPriority(ValidationUtil.isNotBlank(priority) ? priority : "NORMAL");
            req.setHospitalName(hospitalName);
            LocalDate reqDate = DateUtil.parseLocalDate(requestDateStr);
            req.setRequestDate(reqDate != null ? reqDate : LocalDate.now());
            req.setStatus("PENDING");
            req.setNotes(notes);

            requestService.createRequest(req);
            response.sendRedirect(request.getContextPath() + "/admin/requests?success=created");
        } catch (Exception e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("bloodRequest", req);
            request.setAttribute("recipients", recipientService.listRecipients(null, null, "ACTIVE", 1, 100));
            request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
            request.setAttribute("todayDate", LocalDate.now().toString());
            request.getRequestDispatcher("/WEB-INF/views/requests/request-form.jsp").forward(request, response);
        }
    }

    private void viewRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int requestId = 0;
        try {
            requestId = Integer.parseInt(request.getParameter("id"));
        } catch (Exception ignored) {}

        BloodRequest req = requestService.getRequestById(requestId);
        if (req == null) {
            response.sendRedirect(request.getContextPath() + "/admin/requests?error=not_found");
            return;
        }

        Recipient recipient = recipientService.getRecipientById(req.getRecipientId());
        BloodInventory inventory = inventoryService.getInventoryByBloodGroup(req.getBloodGroup());
        List<BloodIssue> issues = requestService.getIssuesForRequest(requestId);

        // Get compatible donor groups for administrative guidance
        BloodGroup bg = BloodGroup.fromCode(req.getBloodGroup());
        List<String> compatibleGroups = bg != null ? bg.getCompatibleDonorGroups() : List.of();

        request.setAttribute("bloodRequest", req);
        request.setAttribute("recipient", recipient);
        request.setAttribute("inventory", inventory);
        request.setAttribute("issues", issues);
        request.setAttribute("compatibleGroups", compatibleGroups);

        request.getRequestDispatcher("/WEB-INF/views/requests/request-details.jsp").forward(request, response);
    }

    private void processRequestStatus(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int requestId = Integer.parseInt(request.getParameter("requestId"));
        String newStatus = request.getParameter("status"); // "APPROVED" or "REJECTED" or "CANCELLED"

        HttpSession session = request.getSession(false);
        Admin admin = (session != null) ? (Admin) session.getAttribute("adminUser") : null;
        String adminUser = (admin != null) ? admin.getUsername() : "Admin";

        try {
            requestService.updateStatus(requestId, newStatus, adminUser);
            response.sendRedirect(request.getContextPath() + "/admin/requests/view?id=" + requestId + "&success=status_updated");
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/admin/requests/view?id=" + requestId + "&error=" + e.getMessage());
        }
    }

    private void issueBlood(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int requestId = Integer.parseInt(request.getParameter("requestId"));
        int unitsToIssue = Integer.parseInt(request.getParameter("unitsToIssue"));
        String notes = ValidationUtil.clean(request.getParameter("notes"));

        HttpSession session = request.getSession(false);
        Admin admin = (session != null) ? (Admin) session.getAttribute("adminUser") : null;
        String issuedBy = (admin != null) ? admin.getUsername() : "Admin";

        try {
            requestService.issueBlood(requestId, unitsToIssue, issuedBy, notes);
            response.sendRedirect(request.getContextPath() + "/admin/requests/view?id=" + requestId + "&success=issued");
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/admin/requests/view?id=" + requestId + "&error=" + e.getMessage());
        }
    }
}
