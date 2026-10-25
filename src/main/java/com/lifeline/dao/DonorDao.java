package com.lifeline.dao;

import com.lifeline.model.Donor;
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
 * Data Access Object for Donor entities.
 */
public class DonorDao {

    private static final Logger logger = LoggerFactory.getLogger(DonorDao.class);

    public boolean insert(Donor donor) {
        String sql = "INSERT INTO donors (full_name, date_of_birth, gender, blood_group, phone, email, address, city, last_donation_date, status, notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, donor.getFullName());
            stmt.setDate(2, DateUtil.toSqlDate(donor.getDateOfBirth()));
            stmt.setString(3, donor.getGender());
            stmt.setString(4, donor.getBloodGroup());
            stmt.setString(5, donor.getPhone());
            stmt.setString(6, donor.getEmail());
            stmt.setString(7, donor.getAddress());
            stmt.setString(8, donor.getCity());
            stmt.setDate(9, DateUtil.toSqlDate(donor.getLastDonationDate()));
            stmt.setString(10, donor.getStatus() != null ? donor.getStatus() : "ACTIVE");
            stmt.setString(11, donor.getNotes());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    donor.setDonorId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error inserting donor: {}", donor.getFullName(), e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return false;
    }

    public boolean update(Donor donor) {
        String sql = "UPDATE donors SET full_name = ?, date_of_birth = ?, gender = ?, blood_group = ?, " +
                     "phone = ?, email = ?, address = ?, city = ?, status = ?, notes = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE donor_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, donor.getFullName());
            stmt.setDate(2, DateUtil.toSqlDate(donor.getDateOfBirth()));
            stmt.setString(3, donor.getGender());
            stmt.setString(4, donor.getBloodGroup());
            stmt.setString(5, donor.getPhone());
            stmt.setString(6, donor.getEmail());
            stmt.setString(7, donor.getAddress());
            stmt.setString(8, donor.getCity());
            stmt.setString(9, donor.getStatus());
            stmt.setString(10, donor.getNotes());
            stmt.setInt(11, donor.getDonorId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating donor ID: {}", donor.getDonorId(), e);
        } finally {
            DatabaseUtil.close(conn, stmt, null);
        }
        return false;
    }

    public boolean delete(int donorId) {
        String sql = "DELETE FROM donors WHERE donor_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, donorId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting donor ID: {}", donorId, e);
        } finally {
            DatabaseUtil.close(conn, stmt, null);
        }
        return false;
    }

    public Donor findById(int donorId) {
        String sql = "SELECT donor_id, full_name, date_of_birth, gender, blood_group, phone, email, address, " +
                     "city, last_donation_date, status, notes, created_at, updated_at " +
                     "FROM donors WHERE donor_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, donorId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving donor by ID: {}", donorId, e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return null;
    }

    public Donor findByPhone(String phone) {
        String sql = "SELECT donor_id, full_name, date_of_birth, gender, blood_group, phone, email, address, " +
                     "city, last_donation_date, status, notes, created_at, updated_at " +
                     "FROM donors WHERE phone = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, phone);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving donor by phone: {}", phone, e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return null;
    }

    public List<Donor> findAll(String search, String bloodGroup, String status, int offset, int limit) {
        List<Donor> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT donor_id, full_name, date_of_birth, gender, blood_group, phone, email, address, " +
                "city, last_donation_date, status, notes, created_at, updated_at FROM donors WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (ValidationUtil.isNotBlank(search)) {
            sql.append("AND (full_name LIKE ? OR phone LIKE ? OR city LIKE ? OR CAST(donor_id AS CHAR) = ?) ");
            String searchPattern = "%" + search.trim() + "%";
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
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

        sql.append("ORDER BY donor_id DESC LIMIT ? OFFSET ?");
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
            logger.error("Error retrieving donors list", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return list;
    }

    public int count(String search, String bloodGroup, String status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM donors WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (ValidationUtil.isNotBlank(search)) {
            sql.append("AND (full_name LIKE ? OR phone LIKE ? OR city LIKE ? OR CAST(donor_id AS CHAR) = ?) ");
            String searchPattern = "%" + search.trim() + "%";
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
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
            logger.error("Error counting donors", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return 0;
    }

    public List<Donor> findRecent(int limit) {
        return findAll(null, null, null, 0, limit);
    }

    public int countAll() {
        return count(null, null, null);
    }

    public boolean updateLastDonationDate(int donorId, LocalDate date, Connection conn) throws SQLException {
        String sql = "UPDATE donors SET last_donation_date = ?, updated_at = CURRENT_TIMESTAMP WHERE donor_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, DateUtil.toSqlDate(date));
            stmt.setInt(2, donorId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Donor mapResultSet(ResultSet rs) throws SQLException {
        Donor donor = new Donor();
        donor.setDonorId(rs.getInt("donor_id"));
        donor.setFullName(rs.getString("full_name"));
        donor.setDateOfBirth(DateUtil.toLocalDate(rs.getDate("date_of_birth")));
        donor.setGender(rs.getString("gender"));
        donor.setBloodGroup(rs.getString("blood_group"));
        donor.setPhone(rs.getString("phone"));
        donor.setEmail(rs.getString("email"));
        donor.setAddress(rs.getString("address"));
        donor.setCity(rs.getString("city"));
        donor.setLastDonationDate(DateUtil.toLocalDate(rs.getDate("last_donation_date")));
        donor.setStatus(rs.getString("status"));
        donor.setNotes(rs.getString("notes"));
        donor.setCreatedAt(DateUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        donor.setUpdatedAt(DateUtil.toLocalDateTime(rs.getTimestamp("updated_at")));
        return donor;
    }
}
