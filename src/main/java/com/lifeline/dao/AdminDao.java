package com.lifeline.dao;

import com.lifeline.model.Admin;
import com.lifeline.util.DatabaseUtil;
import com.lifeline.util.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data Access Object for Administrator accounts.
 * Always utilizes prepared statements for security.
 */
public class AdminDao {

    private static final Logger logger = LoggerFactory.getLogger(AdminDao.class);

    public Admin findByUsername(String username) {
        String sql = "SELECT admin_id, username, password_hash, salt, full_name, email, role, status, created_at, updated_at " +
                     "FROM admins WHERE username = ? AND status = 'ACTIVE'";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving admin by username: {}", username, e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return null;
    }

    public Admin findById(int adminId) {
        String sql = "SELECT admin_id, username, password_hash, salt, full_name, email, role, status, created_at, updated_at " +
                     "FROM admins WHERE admin_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, adminId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving admin by ID: {}", adminId, e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return null;
    }

    public boolean createAdmin(Admin admin) {
        String sql = "INSERT INTO admins (username, password_hash, salt, full_name, email, role, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, admin.getUsername());
            stmt.setString(2, admin.getPasswordHash());
            stmt.setString(3, admin.getSalt());
            stmt.setString(4, admin.getFullName());
            stmt.setString(5, admin.getEmail());
            stmt.setString(6, admin.getRole() != null ? admin.getRole() : "ADMIN");
            stmt.setString(7, admin.getStatus() != null ? admin.getStatus() : "ACTIVE");

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    admin.setAdminId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating admin user: {}", admin.getUsername(), e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return false;
    }

    public boolean updatePassword(int adminId, String newHash, String newSalt) {
        String sql = "UPDATE admins SET password_hash = ?, salt = ?, updated_at = CURRENT_TIMESTAMP WHERE admin_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, newHash);
            stmt.setString(2, newSalt);
            stmt.setInt(3, adminId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating admin password for ID: {}", adminId, e);
        } finally {
            DatabaseUtil.close(conn, stmt, null);
        }
        return false;
    }

    private Admin mapResultSet(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        admin.setAdminId(rs.getInt("admin_id"));
        admin.setUsername(rs.getString("username"));
        admin.setPasswordHash(rs.getString("password_hash"));
        admin.setSalt(rs.getString("salt"));
        admin.setFullName(rs.getString("full_name"));
        admin.setEmail(rs.getString("email"));
        admin.setRole(rs.getString("role"));
        admin.setStatus(rs.getString("status"));
        admin.setCreatedAt(DateUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        admin.setUpdatedAt(DateUtil.toLocalDateTime(rs.getTimestamp("updated_at")));
        return admin;
    }
}
