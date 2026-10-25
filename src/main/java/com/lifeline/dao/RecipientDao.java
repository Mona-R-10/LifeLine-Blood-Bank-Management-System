package com.lifeline.dao;

import com.lifeline.model.Recipient;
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
 * Data Access Object for Recipient entities.
 */
public class RecipientDao {

    private static final Logger logger = LoggerFactory.getLogger(RecipientDao.class);

    public boolean insert(Recipient recipient) {
        String sql = "INSERT INTO recipients (full_name, blood_group, phone, hospital_name, city, request_date, status, notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, recipient.getFullName());
            stmt.setString(2, recipient.getBloodGroup());
            stmt.setString(3, recipient.getPhone());
            stmt.setString(4, recipient.getHospitalName());
            stmt.setString(5, recipient.getCity());
            stmt.setDate(6, DateUtil.toSqlDate(recipient.getRequestDate()));
            stmt.setString(7, recipient.getStatus() != null ? recipient.getStatus() : "ACTIVE");
            stmt.setString(8, recipient.getNotes());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    recipient.setRecipientId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error inserting recipient: {}", recipient.getFullName(), e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return false;
    }

    public boolean update(Recipient recipient) {
        String sql = "UPDATE recipients SET full_name = ?, blood_group = ?, phone = ?, " +
                     "hospital_name = ?, city = ?, request_date = ?, status = ?, notes = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE recipient_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, recipient.getFullName());
            stmt.setString(2, recipient.getBloodGroup());
            stmt.setString(3, recipient.getPhone());
            stmt.setString(4, recipient.getHospitalName());
            stmt.setString(5, recipient.getCity());
            stmt.setDate(6, DateUtil.toSqlDate(recipient.getRequestDate()));
            stmt.setString(7, recipient.getStatus());
            stmt.setString(8, recipient.getNotes());
            stmt.setInt(9, recipient.getRecipientId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating recipient ID: {}", recipient.getRecipientId(), e);
        } finally {
            DatabaseUtil.close(conn, stmt, null);
        }
        return false;
    }

    public boolean delete(int recipientId) {
        String sql = "DELETE FROM recipients WHERE recipient_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, recipientId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting recipient ID: {}", recipientId, e);
        } finally {
            DatabaseUtil.close(conn, stmt, null);
        }
        return false;
    }

    public Recipient findById(int recipientId) {
        String sql = "SELECT recipient_id, full_name, blood_group, phone, hospital_name, city, request_date, status, notes, created_at, updated_at " +
                     "FROM recipients WHERE recipient_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, recipientId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving recipient by ID: {}", recipientId, e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return null;
    }

    public List<Recipient> findAll(String search, String bloodGroup, String status, int offset, int limit) {
        List<Recipient> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT recipient_id, full_name, blood_group, phone, hospital_name, city, request_date, status, notes, created_at, updated_at " +
                "FROM recipients WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (ValidationUtil.isNotBlank(search)) {
            sql.append("AND (full_name LIKE ? OR phone LIKE ? OR city LIKE ? OR hospital_name LIKE ? OR CAST(recipient_id AS CHAR) = ?) ");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(search.trim());
        }
        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (ValidationUtil.isNotBlank(status)) {
            sql.append("AND status = ? ");
            params.add(status.trim());
        }

        sql.append("ORDER BY recipient_id DESC LIMIT ? OFFSET ?");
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
            logger.error("Error retrieving recipients list", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return list;
    }

    public int count(String search, String bloodGroup, String status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM recipients WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (ValidationUtil.isNotBlank(search)) {
            sql.append("AND (full_name LIKE ? OR phone LIKE ? OR city LIKE ? OR hospital_name LIKE ? OR CAST(recipient_id AS CHAR) = ?) ");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(search.trim());
        }
        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (ValidationUtil.isNotBlank(status)) {
            sql.append("AND status = ? ");
            params.add(status.trim());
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
            logger.error("Error counting recipients", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return 0;
    }

    public int countAll() {
        return count(null, null, null);
    }

    private Recipient mapResultSet(ResultSet rs) throws SQLException {
        Recipient r = new Recipient();
        r.setRecipientId(rs.getInt("recipient_id"));
        r.setFullName(rs.getString("full_name"));
        r.setBloodGroup(rs.getString("blood_group"));
        r.setPhone(rs.getString("phone"));
        r.setHospitalName(rs.getString("hospital_name"));
        r.setCity(rs.getString("city"));
        r.setRequestDate(DateUtil.toLocalDate(rs.getDate("request_date")));
        r.setStatus(rs.getString("status"));
        r.setNotes(rs.getString("notes"));
        r.setCreatedAt(DateUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        r.setUpdatedAt(DateUtil.toLocalDateTime(rs.getTimestamp("updated_at")));
        return r;
    }
}
