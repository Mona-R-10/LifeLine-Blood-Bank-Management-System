package com.lifeline.service;

import com.lifeline.dao.BloodIssueDao;
import com.lifeline.dao.BloodRequestDao;
import com.lifeline.dao.DonationDao;
import com.lifeline.dao.DonorDao;
import com.lifeline.dao.InventoryDao;
import com.lifeline.model.BloodInventory;
import com.lifeline.model.BloodIssue;
import com.lifeline.model.BloodRequest;
import com.lifeline.model.Donation;
import com.lifeline.model.Donor;
import com.lifeline.util.CsvExporter;
import com.lifeline.util.DateUtil;

import java.io.IOException;
import java.io.Writer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service generating tabular reports and CSV exports for inventory, donors, donations, and issues.
 */
public class ReportService {

    private final InventoryDao inventoryDao;
    private final DonorDao donorDao;
    private final DonationDao donationDao;
    private final BloodRequestDao requestDao;
    private final BloodIssueDao issueDao;

    public ReportService() {
        this.inventoryDao = new InventoryDao();
        this.donorDao = new DonorDao();
        this.donationDao = new DonationDao();
        this.requestDao = new BloodRequestDao();
        this.issueDao = new BloodIssueDao();
    }

    public ReportService(InventoryDao inventoryDao, DonorDao donorDao,
                         DonationDao donationDao, BloodRequestDao requestDao, BloodIssueDao issueDao) {
        this.inventoryDao = inventoryDao;
        this.donorDao = donorDao;
        this.donationDao = donationDao;
        this.requestDao = requestDao;
        this.issueDao = issueDao;
    }

    public void exportInventoryCsv(Writer writer) throws IOException {
        List<String> headers = Arrays.asList(
                "Blood Group", "Available Units", "Reserved Units", "Issued Units",
                "Total Tracked Units", "Low Stock Threshold", "Status", "Last Updated"
        );

        List<BloodInventory> inventory = inventoryDao.getAllInventory();
        List<List<String>> rows = new ArrayList<>();
        for (BloodInventory inv : inventory) {
            rows.add(Arrays.asList(
                    inv.getBloodGroup(),
                    String.valueOf(inv.getAvailableUnits()),
                    String.valueOf(inv.getReservedUnits()),
                    String.valueOf(inv.getIssuedUnits()),
                    String.valueOf(inv.getTotalTrackedUnits()),
                    String.valueOf(inv.getLowStockThreshold()),
                    inv.isCritical() ? "CRITICAL OUT OF STOCK" : (inv.isLowStock() ? "LOW STOCK" : "NORMAL"),
                    DateUtil.formatDateTime(inv.getLastUpdated())
            ));
        }

        CsvExporter.writeCsv(writer, headers, rows);
    }

    public void exportDonorsCsv(Writer writer, String search, String bloodGroup, String status) throws IOException {
        List<String> headers = Arrays.asList(
                "Donor ID", "Full Name", "Blood Group", "Date of Birth", "Age",
                "Gender", "Phone", "Email", "City", "Address", "Last Donation Date", "Status"
        );

        // Fetch all matching donors (up to 5000 for export)
        List<Donor> donors = donorDao.findAll(search, bloodGroup, status, 0, 5000);
        List<List<String>> rows = new ArrayList<>();
        for (Donor d : donors) {
            rows.add(Arrays.asList(
                    String.valueOf(d.getDonorId()),
                    d.getFullName(),
                    d.getBloodGroup(),
                    DateUtil.formatDate(d.getDateOfBirth()),
                    String.valueOf(d.getAge()),
                    d.getGender(),
                    d.getPhone(),
                    d.getEmail() != null ? d.getEmail() : "",
                    d.getCity(),
                    d.getAddress() != null ? d.getAddress() : "",
                    DateUtil.formatDate(d.getLastDonationDate()),
                    d.getStatus()
            ));
        }

        CsvExporter.writeCsv(writer, headers, rows);
    }

    public void exportDonationsCsv(Writer writer, String search, String bloodGroup, String status,
                                  LocalDate startDate, LocalDate endDate) throws IOException {
        List<String> headers = Arrays.asList(
                "Donation ID", "Donor ID", "Donor Name", "Blood Group", "Units Collected",
                "Donation Date", "Status", "Tested Status", "Recorded By", "Notes"
        );

        List<Donation> donations = donationDao.findAll(search, bloodGroup, status, startDate, endDate, 0, 5000);
        List<List<String>> rows = new ArrayList<>();
        for (Donation d : donations) {
            rows.add(Arrays.asList(
                    String.valueOf(d.getDonationId()),
                    String.valueOf(d.getDonorId()),
                    d.getDonorName() != null ? d.getDonorName() : "",
                    d.getBloodGroup(),
                    String.valueOf(d.getUnitsCollected()),
                    DateUtil.formatDate(d.getDonationDate()),
                    d.getStatus(),
                    d.getTestedStatus(),
                    d.getRecordedBy() != null ? d.getRecordedBy() : "",
                    d.getNotes() != null ? d.getNotes() : ""
            ));
        }

        CsvExporter.writeCsv(writer, headers, rows);
    }

    public void exportRequestsCsv(Writer writer, String search, String bloodGroup, String status, String priority) throws IOException {
        List<String> headers = Arrays.asList(
                "Request ID", "Recipient ID", "Recipient Name", "Blood Group", "Units Requested",
                "Units Issued", "Remaining Units", "Priority", "Hospital", "Request Date", "Status", "Processed By"
        );

        List<BloodRequest> requests = requestDao.findAll(search, bloodGroup, status, priority, 0, 5000);
        List<List<String>> rows = new ArrayList<>();
        for (BloodRequest r : requests) {
            rows.add(Arrays.asList(
                    String.valueOf(r.getRequestId()),
                    String.valueOf(r.getRecipientId()),
                    r.getRecipientName() != null ? r.getRecipientName() : "",
                    r.getBloodGroup(),
                    String.valueOf(r.getUnitsRequested()),
                    String.valueOf(r.getUnitsIssued()),
                    String.valueOf(r.getRemainingUnits()),
                    r.getPriority(),
                    r.getHospitalName() != null ? r.getHospitalName() : "",
                    DateUtil.formatDate(r.getRequestDate()),
                    r.getStatus(),
                    r.getProcessedBy() != null ? r.getProcessedBy() : ""
            ));
        }

        CsvExporter.writeCsv(writer, headers, rows);
    }

    public void exportIssuesCsv(Writer writer, String bloodGroup, LocalDate startDate, LocalDate endDate) throws IOException {
        List<String> headers = Arrays.asList(
                "Issue ID", "Request ID", "Recipient Name", "Blood Group", "Units Issued",
                "Issue Date", "Issued By", "Notes"
        );

        List<BloodIssue> issues = issueDao.findAll(bloodGroup, startDate, endDate, 0, 5000);
        List<List<String>> rows = new ArrayList<>();
        for (BloodIssue i : issues) {
            rows.add(Arrays.asList(
                    String.valueOf(i.getIssueId()),
                    String.valueOf(i.getRequestId()),
                    i.getRecipientName() != null ? i.getRecipientName() : "",
                    i.getBloodGroup(),
                    String.valueOf(i.getUnitsIssued()),
                    DateUtil.formatDateTime(i.getIssueDate()),
                    i.getIssuedBy(),
                    i.getNotes() != null ? i.getNotes() : ""
            ));
        }

        CsvExporter.writeCsv(writer, headers, rows);
    }
}
