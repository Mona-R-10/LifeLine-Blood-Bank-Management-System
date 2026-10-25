package com.lifeline.controller;

import com.lifeline.model.BloodGroup;
import com.lifeline.model.Donor;
import com.lifeline.service.DonorService;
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
 * Controller managing full CRUD operations, search, filters, and pagination for Donors.
 */
@WebServlet(name = "DonorServlet", urlPatterns = {
        "/admin/donors",
        "/admin/donors/new",
        "/admin/donors/view",
        "/admin/donors/edit",
        "/admin/donors/delete"
})
public class DonorServlet extends HttpServlet {

    private final DonorService donorService = new DonorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/donors/new" -> showNewForm(request, response);
            case "/admin/donors/view" -> viewDonor(request, response);
            case "/admin/donors/edit" -> showEditForm(request, response);
            case "/admin/donors" -> listDonors(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/admin/donors/new" -> createDonor(request, response);
            case "/admin/donors/edit" -> updateDonor(request, response);
            case "/admin/donors/delete" -> deleteDonor(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listDonors(HttpServletRequest request, HttpServletResponse response)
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
        int totalDonors = donorService.countDonors(search, bloodGroup, status);
        int totalPages = (int) Math.ceil((double) totalDonors / pageSize);
        if (page > totalPages && totalPages > 0) page = totalPages;

        List<Donor> donors = donorService.listDonors(search, bloodGroup, status, page, pageSize);

        request.setAttribute("donors", donors);
        request.setAttribute("totalDonors", totalDonors);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("search", search);
        request.setAttribute("bloodGroup", bloodGroup);
        request.setAttribute("status", status);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());

        request.getRequestDispatcher("/WEB-INF/views/donors/donor-list.jsp").forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
        request.getRequestDispatcher("/WEB-INF/views/donors/donor-form.jsp").forward(request, response);
    }

    private void createDonor(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Donor donor = extractDonorFromRequest(request);

        try {
            donorService.registerDonor(donor);
            response.sendRedirect(request.getContextPath() + "/admin/donors?success=created");
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("donor", donor);
            request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
            request.getRequestDispatcher("/WEB-INF/views/donors/donor-form.jsp").forward(request, response);
        }
    }

    private void viewDonor(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int donorId = parseId(request.getParameter("id"));
        Donor donor = donorService.getDonorById(donorId);
        if (donor == null) {
            response.sendRedirect(request.getContextPath() + "/admin/donors?error=not_found");
            return;
        }

        request.setAttribute("donor", donor);
        request.getRequestDispatcher("/WEB-INF/views/donors/donor-details.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int donorId = parseId(request.getParameter("id"));
        Donor donor = donorService.getDonorById(donorId);
        if (donor == null) {
            response.sendRedirect(request.getContextPath() + "/admin/donors?error=not_found");
            return;
        }

        request.setAttribute("donor", donor);
        request.setAttribute("isEdit", true);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
        request.getRequestDispatcher("/WEB-INF/views/donors/donor-form.jsp").forward(request, response);
    }

    private void updateDonor(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int donorId = parseId(request.getParameter("donorId"));
        Donor donor = extractDonorFromRequest(request);
        donor.setDonorId(donorId);

        try {
            donorService.updateDonor(donor);
            response.sendRedirect(request.getContextPath() + "/admin/donors/view?id=" + donorId + "&success=updated");
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("donor", donor);
            request.setAttribute("isEdit", true);
            request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
            request.getRequestDispatcher("/WEB-INF/views/donors/donor-form.jsp").forward(request, response);
        }
    }

    private void deleteDonor(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int donorId = parseId(request.getParameter("id"));
        try {
            boolean deleted = donorService.deleteDonor(donorId);
            if (deleted) {
                response.sendRedirect(request.getContextPath() + "/admin/donors?success=deleted");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/donors?error=delete_failed");
            }
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/admin/donors?error=" + e.getMessage());
        }
    }

    private Donor extractDonorFromRequest(HttpServletRequest request) {
        Donor donor = new Donor();
        donor.setFullName(ValidationUtil.clean(request.getParameter("fullName")));
        donor.setDateOfBirth(DateUtil.parseLocalDate(request.getParameter("dateOfBirth")));
        donor.setGender(ValidationUtil.clean(request.getParameter("gender")));
        donor.setBloodGroup(ValidationUtil.clean(request.getParameter("bloodGroup")));
        donor.setPhone(ValidationUtil.clean(request.getParameter("phone")));
        donor.setEmail(ValidationUtil.clean(request.getParameter("email")));
        donor.setCity(ValidationUtil.clean(request.getParameter("city")));
        donor.setAddress(ValidationUtil.clean(request.getParameter("address")));
        donor.setStatus(ValidationUtil.clean(request.getParameter("status")));
        if (ValidationUtil.isBlank(donor.getStatus())) donor.setStatus("ACTIVE");
        donor.setNotes(ValidationUtil.clean(request.getParameter("notes")));
        return donor;
    }

    private int parseId(String idStr) {
        try {
            return Integer.parseInt(idStr);
        } catch (Exception e) {
            return 0;
        }
    }
}
