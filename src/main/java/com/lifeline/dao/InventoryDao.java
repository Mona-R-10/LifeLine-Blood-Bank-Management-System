package com.lifeline.dao;

import com.lifeline.model.BloodInventory;
import com.lifeline.util.DatabaseUtil;
import com.lifeline.util.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Blood Inventory.
 * Supports row locking via SELECT ... FOR UPDATE to eliminate race conditions.
 */
public class InventoryDao {

    private static final Logger logger = LoggerFactory.getLogger(InventoryDao.class);

    public List<BloodInventory> getAllInventory() {
        List<BloodInventory> list = new ArrayList<>();
        // Enforce consistent display ordering of blood groups
        String sql = "SELECT blood_group, available_units, reserved_units, issued_units, low_stock_threshold, last_updated " +
                     "FROM blood_inventory ORDER BY FIELD(blood_group, 'A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving blood inventory", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return list;
    }

    public BloodInventory getByBloodGroup(String bloodGroup) {
        String sql = "SELECT blood_group, available_units, reserved_units, issued_units, low_stock_threshold, last_updated " +
                     "FROM blood_inventory WHERE blood_group = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, bloodGroup);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving inventory for blood group: {}", bloodGroup, e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return null;
    }

    /**
     * Retrieves an inventory row with pessimistic row-locking (FOR UPDATE)
     * within an active transaction connection to prevent race conditions during issuance or donations.
     */
    public BloodInventory getByBloodGroupForUpdate(String bloodGroup, Connection conn) throws SQLException {
        String sql = "SELECT blood_group, available_units, reserved_units, issued_units, low_stock_threshold, last_updated " +
                     "FROM blood_inventory WHERE blood_group = ? FOR UPDATE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, bloodGroup);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    /**
     * Updates available units by a delta (+ for donations/additions, - for issues/reductions).
     * Enforces that available_units cannot drop below 0.
     */
    public boolean updateAvailableUnits(String bloodGroup, int delta, Connection conn) throws SQLException {
        String sql = "UPDATE blood_inventory SET available_units = available_units + ?, last_updated = CURRENT_TIMESTAMP " +
                     "WHERE blood_group = ? AND (available_units + ?) >= 0";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, delta);
            stmt.setString(2, bloodGroup);
            stmt.setInt(3, delta);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean setAvailableUnits(String bloodGroup, int newAvailable, Connection conn) throws SQLException {
        if (newAvailable < 0) {
            return false;
        }
        String sql = "UPDATE blood_inventory SET available_units = ?, last_updated = CURRENT_TIMESTAMP " +
                     "WHERE blood_group = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newAvailable);
            stmt.setString(2, bloodGroup);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean incrementIssuedUnits(String bloodGroup, int units, Connection conn) throws SQLException {
        String sql = "UPDATE blood_inventory SET issued_units = issued_units + ?, last_updated = CURRENT_TIMESTAMP " +
                     "WHERE blood_group = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, units);
            stmt.setString(2, bloodGroup);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateThreshold(String bloodGroup, int threshold) {
        if (threshold < 0) return false;
        String sql = "UPDATE blood_inventory SET low_stock_threshold = ?, last_updated = CURRENT_TIMESTAMP WHERE blood_group = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, threshold);
            stmt.setString(2, bloodGroup);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating threshold for blood group: {}", bloodGroup, e);
        } finally {
            DatabaseUtil.close(conn, stmt, null);
        }
        return false;
    }

    public int getTotalAvailableUnits() {
        String sql = "SELECT COALESCE(SUM(available_units), 0) FROM blood_inventory";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error getting total available blood units", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return 0;
    }

    public int getLowStockCount() {
        String sql = "SELECT COUNT(*) FROM blood_inventory WHERE available_units <= low_stock_threshold";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error getting low stock count", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return 0;
    }

    private BloodInventory mapResultSet(ResultSet rs) throws SQLException {
        BloodInventory inv = new BloodInventory();
        inv.setBloodGroup(rs.getString("blood_group"));
        inv.setAvailableUnits(rs.getInt("available_units"));
        inv.setReservedUnits(rs.getInt("reserved_units"));
        inv.setIssuedUnits(rs.getInt("issued_units"));
        inv.setLowStockThreshold(rs.getInt("low_stock_threshold"));
        inv.setLastUpdated(DateUtil.toLocalDateTime(rs.getTimestamp("last_updated")));
        return inv;
    }
}
