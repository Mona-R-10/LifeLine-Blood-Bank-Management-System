package com.lifeline.dao;

import com.lifeline.model.StockTransaction;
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
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Stock Transaction audit trail.
 */
public class StockTransactionDao {

    private static final Logger logger = LoggerFactory.getLogger(StockTransactionDao.class);

    public boolean insert(StockTransaction tx, Connection conn) throws SQLException {
        String sql = "INSERT INTO stock_transactions (blood_group, transaction_type, units, previous_stock, " +
                     "new_stock, reference_id, reason, performed_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, tx.getBloodGroup());
            stmt.setString(2, tx.getTransactionType());
            stmt.setInt(3, tx.getUnits());
            stmt.setInt(4, tx.getPreviousStock());
            stmt.setInt(5, tx.getNewStock());
            if (tx.getReferenceId() != null) {
                stmt.setInt(6, tx.getReferenceId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }
            stmt.setString(7, tx.getReason());
            stmt.setString(8, tx.getPerformedBy());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        tx.setTransactionId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public List<StockTransaction> findAll(String bloodGroup, String transactionType, int offset, int limit) {
        List<StockTransaction> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT transaction_id, blood_group, transaction_type, units, previous_stock, " +
                "new_stock, reference_id, reason, performed_by, created_at " +
                "FROM stock_transactions WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (ValidationUtil.isNotBlank(transactionType)) {
            sql.append("AND transaction_type = ? ");
            params.add(transactionType.trim());
        }

        sql.append("ORDER BY transaction_id DESC LIMIT ? OFFSET ?");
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
            logger.error("Error retrieving stock transactions", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return list;
    }

    public int count(String bloodGroup, String transactionType) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM stock_transactions WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (ValidationUtil.isNotBlank(bloodGroup)) {
            sql.append("AND blood_group = ? ");
            params.add(bloodGroup.trim());
        }
        if (ValidationUtil.isNotBlank(transactionType)) {
            sql.append("AND transaction_type = ? ");
            params.add(transactionType.trim());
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
            logger.error("Error counting stock transactions", e);
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }
        return 0;
    }

    private StockTransaction mapResultSet(ResultSet rs) throws SQLException {
        StockTransaction tx = new StockTransaction();
        tx.setTransactionId(rs.getInt("transaction_id"));
        tx.setBloodGroup(rs.getString("blood_group"));
        tx.setTransactionType(rs.getString("transaction_type"));
        tx.setUnits(rs.getInt("units"));
        tx.setPreviousStock(rs.getInt("previous_stock"));
        tx.setNewStock(rs.getInt("new_stock"));
        int refId = rs.getInt("reference_id");
        if (!rs.wasNull()) {
            tx.setReferenceId(refId);
        }
        tx.setReason(rs.getString("reason"));
        tx.setPerformedBy(rs.getString("performed_by"));
        tx.setCreatedAt(DateUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        return tx;
    }
}
