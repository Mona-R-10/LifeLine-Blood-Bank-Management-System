package com.lifeline.dao;

import com.lifeline.model.Donation;
import com.lifeline.util.DatabaseUtil;
import com.lifeline.util.DateUtil;
import com.lifeline.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Donation records.
 */
public class DonationDao {

    private static final Logger logger = LoggerFactory.getLogger(DonationDao.class);

    public boolean insert(Donation donation, Connection conn) throws SQLException {
        String sql = "INSERT INTO donations (donor_id, blood_group, units_collected, donation_date, status, tested_status, notes, recorded_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, donation.getDonorId());
            stmt.setString(2, donation.getBloodGroup());
            stmt.setInt(3, donation.getUnitsCollected());
            stmt.setDate(4, DateUtil.toSqlDate(donation.getDonationDate()));
            stmt.setString(5, donation.getStatus() != null ? donation.getStatus() : "APPROVED");
            stmt.setString(6, donation.getTestedStatus() != null ? donation.getTestedStatus() : "TESTED_SAFE");
            stmt.setString(7, donation.getNotes());
            stmt.setString(8, donation.getRecordedBy());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        donation.setDonationId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public Donation findById(int donationId) {
        String sql = "SELECT d.donation_id, d.donor_id, dn.full_name AS donor_name, dn.phone AS donor_phone, " +
                     "d.blood_group, d.units_collected, d.donation_date, d.status, d.tested_status, d.notes, " +
                     "d.recorded_by, d.created_at " +
                     "FROM donations d " +
                     "LEFT JOIN donors dn ON d.donor_id = dn.donor_id " +
                     "WHERE d.donation_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, donationId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving donation ID: {}", donationId, e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return null;
    }

    public List<Donation> findAll(String search, String bloodGroup, String status,
                                  LocalDate startDate, LocalDate endDate, int offset, int limit) {
        List<Donation> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT d.donation_id, d.donor_id, dn.full_name AS donor_name, dn.phone AS donor_phone, " +
                "d.blood_group, d.units_collected, d.donation_date, d.status, d.tested_status, d.notes, " +
                "d.recorded_by, d.created_at " +
                "FROM donations d " +
                "LEFT JOIN donors dn ON d.donor_id = dn.donor_id " +
                "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (ValidationUtil.isNotBlank(search)) {
            sql.append("AND (dn.full_name LIKE ? OR dn.phone LIKE ? OR CAST(d.donation_id AS CHAR) = ?) ");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(search.trim());
        }
        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND d.blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (ValidationUtil.isNotBlank(status)) {
            sql.append("AND d.status = ? ");
            params.add(status.trim());
        }
        if (startDate != null) {
            sql.append("AND d.donation_date >= ? ");
            params.add(DateUtil.toSqlDate(startDate));
        }
        if (endDate != null) {
            sql.append("AND d.donation_date <= ? ");
            params.add(DateUtil.toSqlDate(endDate));
        }

        sql.append("ORDER BY d.donation_id DESC LIMIT ? OFFSET ?");
        params.add(limit > 0 ? limit : 20);
        params.add(Math.max(0, offset));

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving donations list", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return list;
    }

    public int count(String search, String bloodGroup, String status, LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM donations d " +
                "LEFT JOIN donors dn ON d.donor_id = dn.donor_id " +
                "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (ValidationUtil.isNotBlank(search)) {
            sql.append("AND (dn.full_name LIKE ? OR dn.phone LIKE ? OR CAST(d.donation_id AS CHAR) = ?) ");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(search.trim());
        }
        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND d.blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (ValidationUtil.isNotBlank(status)) {
            sql.append("AND d.status = ? ");
            params.add(status.trim());
        }
        if (startDate != null) {
            sql.append("AND d.donation_date >= ? ");
            params.add(DateUtil.toSqlDate(startDate));
        }
        if (endDate != null) {
            sql.append("AND d.donation_date <= ? ");
            params.add(DateUtil.toSqlDate(endDate));
        }

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting donations", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return 0;
    }

    public List<Donation> findRecent(int limit) {
        return findAll(null, null, null, null, null, 0, limit);
    }

    public int countAll() {
        return count(null, null, null, null, null);
    }

    public boolean updateStatus(int donationId, String status, Connection conn) throws SQLException {
        String sql = "UPDATE donations SET status = ? WHERE donation_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, donationId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Donation mapResultSet(ResultSet rs) throws SQLException {
        Donation d = new Donation();
        d.setDonationId(rs.getInt("donation_id"));
        d.setDonorId(rs.getInt("donor_id"));
        d.setDonorName(rs.getString("donor_name"));
        d.setDonorPhone(rs.getString("donor_phone"));
        d.setBloodGroup(rs.getString("blood_group"));
        d.setUnitsCollected(rs.getInt("units_collected"));
        d.setDonationDate(DateUtil.toLocalDate(rs.getDate("donation_date")));
        d.setStatus(rs.getString("status"));
        d.setTestedStatus(rs.getString("tested_status"));
        d.setNotes(rs.getString("notes"));
        d.setRecordedBy(rs.getString("recorded_by"));
        d.setCreatedAt(DateUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        return d;
    }
}
