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

/**
 * Controller allowing voluntary blood donors to self-register from the public website.
 */
@WebServlet(name = "PublicDonorRegistrationServlet", urlPatterns = {"/register-donor"})
public class PublicDonorRegistrationServlet extends HttpServlet {

    private final DonorService donorService = new DonorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
        request.getRequestDispatcher("/WEB-INF/views/public/donate.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullName = ValidationUtil.clean(request.getParameter("fullName"));
        String dobStr = ValidationUtil.clean(request.getParameter("dateOfBirth"));
        String gender = ValidationUtil.clean(request.getParameter("gender"));
        String bloodGroup = ValidationUtil.clean(request.getParameter("bloodGroup"));
        String phone = ValidationUtil.clean(request.getParameter("phone"));
        String email = ValidationUtil.clean(request.getParameter("email"));
        String city = ValidationUtil.clean(request.getParameter("city"));
        String address = ValidationUtil.clean(request.getParameter("address"));
        String notes = ValidationUtil.clean(request.getParameter("notes"));

        LocalDate dob = DateUtil.parseLocalDate(dobStr);

        Donor donor = new Donor();
        donor.setFullName(fullName);
        donor.setDateOfBirth(dob);
        donor.setGender(gender);
        donor.setBloodGroup(bloodGroup);
        donor.setPhone(phone);
        donor.setEmail(email);
        donor.setCity(city);
        donor.setAddress(address);
        donor.setStatus("ACTIVE");
        donor.setNotes(notes != null ? "[Public Registration] " + notes : "[Public Registration]");

        try {
            donorService.registerDonor(donor);
            response.sendRedirect(request.getContextPath() + "/register-donor?success=true");
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("donor", donor);
            request.setAttribute("dobStr", dobStr);
            request.setAttribute("bloodGroups", BloodGroup.getAllCodes());
            request.getRequestDispatcher("/WEB-INF/views/public/donate.jsp").forward(request, response);
        }
    }
}
