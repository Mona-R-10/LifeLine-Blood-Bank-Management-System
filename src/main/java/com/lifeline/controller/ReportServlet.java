package com.lifeline.controller;

import com.lifeline.model.BloodGroup;
import com.lifeline.service.BloodRequestService;
import com.lifeline.service.DonationService;
import com.lifeline.service.DonorService;
import com.lifeline.service.InventoryService;
import com.lifeline.service.ReportService;
import com.lifeline.util.DateUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * Controller managing Reports presentation and secure CSV exports.
 */
@WebServlet(name = "ReportServlet", urlPatterns = {
        "/admin/reports",
        "/admin/reports/export"
})
public class ReportServlet extends HttpServlet {

    private final ReportService reportService = new ReportService();
    private final InventoryService inventoryService = new InventoryService();
    private final DonorService donorService = new DonorService();
    private final DonationService donationService = new DonationService();
    private final BloodRequestService requestService = new BloodRequestService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/admin/reports/export".equalsIgnoreCase(path)) {
            handleCsvExport(request, response);
        } else {
            showReportsDashboard(request, response);
        }
    }

    private void showReportsDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String tab = request.getParameter("tab");
        if (tab == null || tab.isEmpty()) tab = "inventory";

        request.setAttribute("activeTab", tab);
        request.setAttribute("bloodGroups", BloodGroup.getAllCodes());

        // Load preview datasets for active tab
        switch (tab) {
            case "inventory" -> request.setAttribute("inventoryList", inventoryService.getAllInventory());
            case "donors" -> request.setAttribute("donorList", donorService.listDonors(null, null, null, 1, 20));
            case "donations" -> request.setAttribute("donationList", donationService.listDonations(null, null, null, null, null, 1, 20));
            case "requests" -> request.setAttribute("requestList", requestService.listRequests(null, null, null, null, 1, 20));
            case "issues" -> request.setAttribute("issueList", requestService.listAllIssues(null, null, null, 1, 20));
        }

        request.getRequestDispatcher("/WEB-INF/views/reports/reports-index.jsp").forward(request, response);
    }

    private void handleCsvExport(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String type = request.getParameter("type");
        String bloodGroup = request.getParameter("bloodGroup");
        String status = request.getParameter("status");
        String search = request.getParameter("search");
        String priority = request.getParameter("priority");
        LocalDate startDate = DateUtil.parseLocalDate(request.getParameter("startDate"));
        LocalDate endDate = DateUtil.parseLocalDate(request.getParameter("endDate"));

        String filename = "lifeline-" + (type != null ? type : "report") + "-" + LocalDate.now() + ".csv";

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        Writer writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);

        // UTF-8 BOM so Microsoft Excel correctly recognizes Unicode characters
        writer.write('\ufeff');

        try {
            switch (type != null ? type.toLowerCase() : "") {
                case "inventory" -> reportService.exportInventoryCsv(writer);
                case "donors" -> reportService.exportDonorsCsv(writer, search, bloodGroup, status);
                case "donations" -> reportService.exportDonationsCsv(writer, search, bloodGroup, status, startDate, endDate);
                case "requests" -> reportService.exportRequestsCsv(writer, search, bloodGroup, status, priority);
                case "issues" -> reportService.exportIssuesCsv(writer, bloodGroup, startDate, endDate);
                default -> writer.write("Invalid report type specified.\r\n");
            }
        } finally {
            writer.flush();
        }
    }
}
