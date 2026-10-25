package com.lifeline.controller;

import com.lifeline.model.BloodGroup;
import com.lifeline.model.Recipient;
import com.lifeline.service.RecipientService;
import com.lifeline.util.DateUtil;
import com.lifeline.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller managing full CRUD operations, search, filters, and pagination for Recipients.
 */
@WebServlet(name = "RecipientServlet", urlPatterns = {
        "/admin/recipients",
        "/admin/recipients/new",
        "/admin/recipients/view",
        "/admin/recipients/edit",
        "/admin/recipients/delete"
})
public class RecipientServlet extends HttpServlet {

    private final RecipientService recipientService = new RecipientService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/recipients/new" -> showNewForm(request, response);
            case "/admin/recipients/view" -> viewRecipient(request, response);
            case "/admin/recipients/edit" -> showEditForm(request, response);
            case "/admin/recipients" -> listRecipients(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/recipients/new" -> createRecipient(request, response);
            case "/admin/recipients/edit" -> updateRecipient(request, response);
            case "/admin/recipients/delete" -> deleteRecipient(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listRecipients(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String search = request.getParameter("search");
        String bloodGroup = request.getParameter("bloodGroup");
        String status = request.getParameter("status");

        int page = 1;
        try {
            String pageStr = request.getParameter("page");
            if (pageStr != null) page = Integer.parseInt(pageStr);
        } catch (NumberFormatException ignored) {}

        int pageSize = 10;
        int totalRecipients = recipientService.countRecipients(search, bloodGroup, status);
        int totalPages = (int) Math.ceil((double) totalRecipients / pageSize);
        if (page > totalPages && totalPages > 0) page = totalPages;

        List<Recipient> recipients = recipientService.listRecipients(search, bloodGroup, status, page, pageSize);

        request.setAttribute("recipients", recipients);
        request.setAttribute("totalRecipients", totalRecipients);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("search", search);
        request.setAttribute("bloodGroup", bloodGroup);
        request.setAttribute("status", status);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());

        request.getRequestDispatcher("/WEB-INF/views/recipients/recipient-list.jsp").forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
        request.getRequestDispatcher("/WEB-INF/views/recipients/recipient-form.jsp").forward(request, response);
    }

    private void createRecipient(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Recipient recipient = extractRecipientFromRequest(request);

        try {
            recipientService.registerRecipient(recipient);
            response.sendRedirect(request.getContextPath() + "/admin/recipients?success=created");
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("recipient", recipient);
            request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
            request.getRequestDispatcher("/WEB-INF/views/recipients/recipient-form.jsp").forward(request, response);
        }
    }

    private void viewRecipient(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int recipientId = parseId(request.getParameter("id"));
        Recipient recipient = recipientService.getRecipientById(recipientId);
        if (recipient == null) {
            response.sendRedirect(request.getContextPath() + "/admin/recipients?error=not_found");
            return;
        }

        request.setAttribute("recipient", recipient);
        request.getRequestDispatcher("/WEB-INF/views/recipients/recipient-details.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int recipientId = parseId(request.getParameter("id"));
        Recipient recipient = recipientService.getRecipientById(recipientId);
        if (recipient == null) {
            response.sendRedirect(request.getContextPath() + "/admin/recipients?error=not_found");
            return;
        }

        request.setAttribute("recipient", recipient);
        request.setAttribute("isEdit", true);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
        request.getRequestDispatcher("/WEB-INF/views/recipients/recipient-form.jsp").forward(request, response);
    }

    private void updateRecipient(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int recipientId = parseId(request.getParameter("recipientId"));
        Recipient recipient = extractRecipientFromRequest(request);
        recipient.setRecipientId(recipientId);

        try {
            recipientService.updateRecipient(recipient);
            response.sendRedirect(request.getContextPath() + "/admin/recipients/view?id=" + recipientId + "&success=updated");
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("recipient", recipient);
            request.setAttribute("isEdit", true);
            request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
            request.getRequestDispatcher("/WEB-INF/views/recipients/recipient-form.jsp").forward(request, response);
        }
    }

    private void deleteRecipient(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int recipientId = parseId(request.getParameter("id"));
        try {
            boolean deleted = recipientService.deleteRecipient(recipientId);
            if (deleted) {
                response.sendRedirect(request.getContextPath() + "/admin/recipients?success=deleted");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/recipients?error=delete_failed");
            }
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/admin/recipients?error=" + e.getMessage());
        }
    }

    private Recipient extractRecipientFromRequest(HttpServletRequest request) {
        Recipient r = new Recipient();
        r.setFullName(ValidationUtil.clean(request.getParameter("fullName")));
        r.setBloodGroup(ValidationUtil.clean(request.getParameter("bloodGroup")));
        r.setPhone(ValidationUtil.clean(request.getParameter("phone")));
        r.setHospitalName(ValidationUtil.clean(request.getParameter("hospitalName")));
        r.setCity(ValidationUtil.clean(request.getParameter("city")));
        LocalDate reqDate = DateUtil.parseLocalDate(request.getParameter("requestDate"));
        r.setRequestDate(reqDate != null ? reqDate : LocalDate.now());
        r.setStatus(ValidationUtil.clean(request.getParameter("status")));
        if (ValidationUtil.isBlank(r.getStatus())) r.setStatus("ACTIVE");
        r.setNotes(ValidationUtil.clean(request.getParameter("notes")));
        return r;
    }

    private int parseId(String idStr) {
        try {
            return Integer.parseInt(idStr);
        } catch (Exception e) {
            return 0;
        }
    }
}
