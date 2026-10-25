package com.lifeline.controller;

import com.lifeline.model.Admin;
import com.lifeline.model.BloodGroup;
import com.lifeline.model.Donation;
import com.lifeline.model.Donor;
import com.lifeline.service.DonationService;
import com.lifeline.service.DonorService;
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
 * Controller managing Blood Donation records, collections, and status tracking.
 */
@WebServlet(name = "DonationServlet", urlPatterns = {
        "/admin/donations",
        "/admin/donations/new",
        "/admin/donations/view"
})
public class DonationServlet extends HttpServlet {

    private final DonationService donationService = new DonationService();
    private final DonorService donorService = new DonorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/donations/new" -> showNewForm(request, response);
            case "/admin/donations/view" -> viewDonation(request, response);
            case "/admin/donations" -> listDonations(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/admin/donations/new".equalsIgnoreCase(path)) {
            recordDonation(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listDonations(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String search = request.getParameter("search");
        String bloodGroup = request.getParameter("bloodGroup");
        String status = request.getParameter("status");
        String startStr = request.getParameter("startDate");
        String endStr = request.getParameter("endDate");

        LocalDate startDate = DateUtil.parseLocalDate(startStr);
        LocalDate endDate = DateUtil.parseLocalDate(endStr);

        int page = 1;
        try {
            String pageStr = request.getParameter("page");
            if (pageStr != null) page = Integer.parseInt(pageStr);
        } catch (NumberFormatException ignored) {}

        int pageSize = 10;
        int totalDonations = donationService.countDonations(search, bloodGroup, status, startDate, endDate);
        int totalPages = (int) Math.ceil((double) totalDonations / pageSize);
        if (page > totalPages && totalPages > 0) page = totalPages;

        List<Donation> donations = donationService.listDonations(search, bloodGroup, status, startDate, endDate, page, pageSize);

        request.setAttribute("donations", donations);
        request.setAttribute("totalDonations", totalDonations);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("search", search);
        request.setAttribute("bloodGroup", bloodGroup);
        request.setAttribute("status", status);
        request.setAttribute("startDate", startStr);
        request.setAttribute("endDate", endStr);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());

        request.getRequestDispatcher("/WEB-INF/views/donations/donation-list.jsp").forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Check if pre-selected donor ID was passed from donor details
        String donorIdParam = request.getParameter("donorId");
        if (donorIdParam != null) {
            try {
                int donorId = Integer.parseInt(donorIdParam);
                Donor donor = donorService.getDonorById(donorId);
                if (donor != null) {
                    request.setAttribute("selectedDonor", donor);
                }
            } catch (NumberFormatException ignored) {}
        }

        // Load active donors for selection dropdown
        List<Donor> donors = donorService.listDonors(null, null, "ACTIVE", 1, 100);
        request.setAttribute("donors", donors);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
        request.setAttribute("todayDate", LocalDate.now().toString());

        request.getRequestDispatcher("/WEB-INF/views/donations/donation-form.jsp").forward(request, response);
    }

    private void recordDonation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String donorIdStr = request.getParameter("donorId");
        String bloodGroup = ValidationUtil.clean(request.getParameter("bloodGroup"));
        String unitsStr = request.getParameter("unitsCollected");
        String donationDateStr = request.getParameter("donationDate");
        String status = ValidationUtil.clean(request.getParameter("status"));
        String testedStatus = ValidationUtil.clean(request.getParameter("testedStatus"));
        String notes = ValidationUtil.clean(request.getParameter("notes"));

        HttpSession session = request.getSession(false);
        Admin admin = (session != null) ? (Admin) session.getAttribute("adminUser") : null;
        String recordedBy = (admin != null) ? admin.getUsername() : "Admin";

        Donation donation = new Donation();
        try {
            int donorId = Integer.parseInt(donorIdStr);
            donation.setDonorId(donorId);
            donation.setBloodGroup(bloodGroup);
            donation.setUnitsCollected(Integer.parseInt(unitsStr));
            donation.setDonationDate(DateUtil.parseLocalDate(donationDateStr));
            donation.setStatus(ValidationUtil.isNotBlank(status) ? status : "APPROVED");
            donation.setTestedStatus(ValidationUtil.isNotBlank(testedStatus) ? testedStatus : "TESTED_SAFE");
            donation.setNotes(notes);
            donation.setRecordedBy(recordedBy);

            donationService.recordDonation(donation);
            response.sendRedirect(request.getContextPath() + "/admin/donations?success=created");
        } catch (Exception e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("donation", donation);
            request.setAttribute("donors", donorService.listDonors(null, null, "ACTIVE", 1, 100));
            request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
            request.setAttribute("todayDate", LocalDate.now().toString());
            request.getRequestDispatcher("/WEB-INF/views/donations/donation-form.jsp").forward(request, response);
        }
    }

    private void viewDonation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int donationId = 0;
        try {
            donationId = Integer.parseInt(request.getParameter("id"));
        } catch (Exception ignored) {}

        Donation donation = donationService.getDonationById(donationId);
        if (donation == null) {
            response.sendRedirect(request.getContextPath() + "/admin/donations?error=not_found");
            return;
        }

        Donor donor = donorService.getDonorById(donation.getDonorId());
        request.setAttribute("donation", donation);
        request.setAttribute("donor", donor);
        request.getRequestDispatcher("/WEB-INF/views/donations/donation-details.jsp").forward(request, response);
    }
}
