package com.lifeline.dao;

import com.lifeline.model.BloodRequest;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Blood Requests.
 */
public class BloodRequestDao {

    private static final Logger logger = LoggerFactory.getLogger(BloodRequestDao.class);

    public boolean insert(BloodRequest req) {
        String sql = "INSERT INTO blood_requests (recipient_id, blood_group, units_requested, units_issued, request_date, priority, hospital_name, status, notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, req.getRecipientId());
            stmt.setString(2, req.getBloodGroup());
            stmt.setInt(3, req.getUnitsRequested());
            stmt.setInt(4, 0);
            stmt.setDate(5, DateUtil.toSqlDate(req.getRequestDate()));
            stmt.setString(6, req.getPriority() != null ? req.getPriority() : "NORMAL");
            stmt.setString(7, req.getHospitalName());
            stmt.setString(8, req.getStatus() != null ? req.getStatus() : "PENDING");
            stmt.setString(9, req.getNotes());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    req.setRequestId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error inserting blood request", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return false;
    }

    public boolean update(BloodRequest req) {
        String sql = "UPDATE blood_requests SET blood_group = ?, units_requested = ?, priority = ?, " +
                     "hospital_name = ?, notes = ? WHERE request_id = ? AND status = 'PENDING'";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, req.getBloodGroup());
            stmt.setInt(2, req.getUnitsRequested());
            stmt.setString(3, req.getPriority());
            stmt.setString(4, req.getHospitalName());
            stmt.setString(5, req.getNotes());
            stmt.setInt(6, req.getRequestId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating blood request ID: {}", req.getRequestId(), e);
        } finally {
            DatabaseUtil.close(conn, stmt, null);
        }
        return false;
    }

    public boolean updateStatus(int requestId, String status, String processedBy, Connection conn) throws SQLException {
        String sql = "UPDATE blood_requests SET status = ?, processed_by = ?, processed_date = CURRENT_TIMESTAMP WHERE request_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setString(2, processedBy);
            stmt.setInt(3, requestId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateUnitsIssued(int requestId, int unitsIssued, String status, Connection conn) throws SQLException {
        String sql = "UPDATE blood_requests SET units_issued = ?, status = ? WHERE request_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, unitsIssued);
            stmt.setString(2, status);
            stmt.setInt(3, requestId);
            return stmt.executeUpdate() > 0;
        }
    }

    public BloodRequest findById(int requestId) {
        String sql = "SELECT r.request_id, r.recipient_id, rc.full_name AS recipient_name, rc.phone AS recipient_phone, " +
                     "r.blood_group, r.units_requested, r.units_issued, r.request_date, r.priority, r.hospital_name, " +
                     "r.status, r.notes, r.processed_by, r.processed_date, r.created_at " +
                     "FROM blood_requests r " +
                     "LEFT JOIN recipients rc ON r.recipient_id = rc.recipient_id " +
                     "WHERE r.request_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, requestId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving blood request ID: {}", requestId, e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return null;
    }

    /**
     * Pessimistic lock on blood request row (FOR UPDATE) within a transaction
     * to eliminate concurrent issue attempts.
     */
    public BloodRequest findByIdForUpdate(int requestId, Connection conn) throws SQLException {
        String sql = "SELECT r.request_id, r.recipient_id, rc.full_name AS recipient_name, rc.phone AS recipient_phone, " +
                     "r.blood_group, r.units_requested, r.units_issued, r.request_date, r.priority, r.hospital_name, " +
                     "r.status, r.notes, r.processed_by, r.processed_date, r.created_at " +
                     "FROM blood_requests r " +
                     "LEFT JOIN recipients rc ON r.recipient_id = rc.recipient_id " +
                     "WHERE r.request_id = ? FOR UPDATE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, requestId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public List<BloodRequest> findAll(String search, String bloodGroup, String status, String priority, int offset, int limit) {
        List<BloodRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT r.request_id, r.recipient_id, rc.full_name AS recipient_name, rc.phone AS recipient_phone, " +
                "r.blood_group, r.units_requested, r.units_issued, r.request_date, r.priority, r.hospital_name, " +
                "r.status, r.notes, r.processed_by, r.processed_date, r.created_at " +
                "FROM blood_requests r " +
                "LEFT JOIN recipients rc ON r.recipient_id = rc.recipient_id " +
                "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (ValidationUtil.isNotBlank(search)) {
            sql.append("AND (rc.full_name LIKE ? OR rc.phone LIKE ? OR r.hospital_name LIKE ? OR CAST(r.request_id AS CHAR) = ?) ");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(search.trim());
        }
        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND r.blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (ValidationUtil.isNotBlank(status)) {
            sql.append("AND r.status = ? ");
            params.add(status.trim());
        }
        if (ValidationUtil.isNotBlank(priority)) {
            sql.append("AND r.priority = ? ");
            params.add(priority.trim());
        }

        sql.append("ORDER BY CASE r.priority WHEN 'CRITICAL' THEN 1 WHEN 'URGENT' THEN 2 ELSE 3 END, r.request_id DESC LIMIT ? OFFSET ?");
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
            logger.error("Error retrieving blood requests list", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return list;
    }

    public int count(String search, String bloodGroup, String status, String priority) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM blood_requests r " +
                "LEFT JOIN recipients rc ON r.recipient_id = rc.recipient_id " +
                "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (ValidationUtil.isNotBlank(search)) {
            sql.append("AND (rc.full_name LIKE ? OR rc.phone LIKE ? OR r.hospital_name LIKE ? OR CAST(r.request_id AS CHAR) = ?) ");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(search.trim());
        }
        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND r.blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (ValidationUtil.isNotBlank(status)) {
            sql.append("AND r.status = ? ");
            params.add(status.trim());
        }
        if (ValidationUtil.isNotBlank(priority)) {
            sql.append("AND r.priority = ? ");
            params.add(priority.trim());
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
            logger.error("Error counting blood requests", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return 0;
    }

    public List<BloodRequest> findRecent(int limit) {
        return findAll(null, null, null, null, 0, limit);
    }

    public int getPendingCount() {
        return count(null, null, "PENDING", null);
    }

    private BloodRequest mapResultSet(ResultSet rs) throws SQLException {
        BloodRequest r = new BloodRequest();
        r.setRequestId(rs.getInt("request_id"));
        r.setRecipientId(rs.getInt("recipient_id"));
        r.setRecipientName(rs.getString("recipient_name"));
        r.setRecipientPhone(rs.getString("recipient_phone"));
        r.setBloodGroup(rs.getString("blood_group"));
        r.setUnitsRequested(rs.getInt("units_requested"));
        r.setUnitsIssued(rs.getInt("units_issued"));
        r.setRequestDate(DateUtil.toLocalDate(rs.getDate("request_date")));
        r.setPriority(rs.getString("priority"));
        r.setHospitalName(rs.getString("hospital_name"));
        r.setStatus(rs.getString("status"));
        r.setNotes(rs.getString("notes"));
        r.setProcessedBy(rs.getString("processed_by"));
        r.setProcessedDate(DateUtil.toLocalDateTime(rs.getTimestamp("processed_date")));
        r.setCreatedAt(DateUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        return r;
    }
}
