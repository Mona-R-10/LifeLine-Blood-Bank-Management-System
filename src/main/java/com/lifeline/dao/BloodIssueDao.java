package com.lifeline.dao;

import com.lifeline.model.BloodIssue;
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
 * Data Access Object for Blood Issue records.
 */
public class BloodIssueDao {

    private static final Logger logger = LoggerFactory.getLogger(BloodIssueDao.class);

    public boolean insert(BloodIssue issue, Connection conn) throws SQLException {
        String sql = "INSERT INTO blood_issues (request_id, blood_group, units_issued, issued_by, notes) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, issue.getRequestId());
            stmt.setString(2, issue.getBloodGroup());
            stmt.setInt(3, issue.getUnitsIssued());
            stmt.setString(4, issue.getIssuedBy());
            stmt.setString(5, issue.getNotes());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        issue.setIssueId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public List<BloodIssue> findByRequestId(int requestId) {
        List<BloodIssue> list = new ArrayList<>();
        String sql = "SELECT i.issue_id, i.request_id, rc.full_name AS recipient_name, i.blood_group, " +
                     "i.units_issued, i.issue_date, i.issued_by, i.notes " +
                     "FROM blood_issues i " +
                     "JOIN blood_requests r ON i.request_id = r.request_id " +
                     "JOIN recipients rc ON r.recipient_id = rc.recipient_id " +
                     "WHERE i.request_id = ? ORDER BY i.issue_id DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, requestId);
            rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving blood issues for request ID: {}", requestId, e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return list;
    }

    public List<BloodIssue> findAll(String bloodGroup, LocalDate startDate, LocalDate endDate, int offset, int limit) {
        List<BloodIssue> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT i.issue_id, i.request_id, rc.full_name AS recipient_name, i.blood_group, " +
                "i.units_issued, i.issue_date, i.issued_by, i.notes " +
                "FROM blood_issues i " +
                "JOIN blood_requests r ON i.request_id = r.request_id " +
                "JOIN recipients rc ON r.recipient_id = rc.recipient_id " +
                "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND i.blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (startDate != null) {
            sql.append("AND DATE(i.issue_date) >= ? ");
            params.add(DateUtil.toSqlDate(startDate));
        }
        if (endDate != null) {
            sql.append("AND DATE(i.issue_date) <= ? ");
            params.add(DateUtil.toSqlDate(endDate));
        }

        sql.append("ORDER BY i.issue_id DESC LIMIT ? OFFSET ?");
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
            logger.error("Error retrieving all blood issues", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return list;
    }

    public int count(String bloodGroup, LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM blood_issues i WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND i.blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (startDate != null) {
            sql.append("AND DATE(i.issue_date) >= ? ");
            params.add(DateUtil.toSqlDate(startDate));
        }
        if (endDate != null) {
            sql.append("AND DATE(i.issue_date) <= ? ");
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
            logger.error("Error counting blood issues", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return 0;
    }

    private BloodIssue mapResultSet(ResultSet rs) throws SQLException {
        BloodIssue issue = new BloodIssue();
        issue.setIssueId(rs.getInt("issue_id"));
        issue.setRequestId(rs.getInt("request_id"));
        issue.setRecipientName(rs.getString("recipient_name"));
        issue.setBloodGroup(rs.getString("blood_group"));
        issue.setUnitsIssued(rs.getInt("units_issued"));
        issue.setIssueDate(DateUtil.toLocalDateTime(rs.getTimestamp("issue_date")));
        issue.setIssuedBy(rs.getString("issued_by"));
        issue.setNotes(rs.getString("notes"));
        return issue;
    }
}
