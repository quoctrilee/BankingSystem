package com.bank.server.dao;

import com.bank.server.model.Hold;
import java.sql.*;
import java.math.BigDecimal;
import java.util.Optional;

public class HoldsDAO {
	// Insert a new hold row (caller must ensure idempotency if needed)
	public boolean insertHold(String txUuid, String accountNumber, Integer cardId, Integer atmId, BigDecimal amount,
			Timestamp expiresAt, String sessionId, String metadata) throws SQLException {
		String sql = "INSERT INTO holds (tx_uuid, account_number, card_id, atm_id, amount, status, expires_at, created_by_session, metadata) "
				+ "VALUES (?, ?, ?, ?, ?, 'HELD', ?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, txUuid);
			ps.setString(2, accountNumber);
			if (cardId != null)
				ps.setInt(3, cardId);
			else
				ps.setNull(3, Types.INTEGER);
			if (atmId != null)
				ps.setInt(4, atmId);
			else
				ps.setNull(4, Types.INTEGER);
			ps.setBigDecimal(5, amount);
			if (expiresAt != null)
				ps.setTimestamp(6, expiresAt);
			else
				ps.setNull(6, Types.TIMESTAMP);
			if (sessionId != null)
				ps.setString(7, sessionId);
			else
				ps.setNull(7, Types.CHAR);
			if (metadata != null)
				ps.setString(8, metadata);
			else
				ps.setNull(8, Types.VARCHAR);
			return ps.executeUpdate() > 0;
		}
	}

	// Get hold by txUuid (no FOR UPDATE here - caller can choose)
	public Optional<Hold> getHoldByTxUuid(String txUuid) throws SQLException {
		String sql = "SELECT * FROM holds WHERE tx_uuid = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, txUuid);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				Hold h = new Hold(rs.getLong("hold_id"), rs.getString("tx_uuid"), rs.getString("account_number"),
						rs.getObject("card_id") != null ? rs.getInt("card_id") : null,
						rs.getObject("atm_id") != null ? rs.getInt("atm_id") : null, rs.getBigDecimal("amount"),
						rs.getString("status"), rs.getTimestamp("created_at"), rs.getTimestamp("expires_at"),
						rs.getString("created_by_session"), rs.getString("metadata"));
				return Optional.of(h);
			}
		}
		return Optional.empty();
	}

	// For settle/release we want the SELECT ... FOR UPDATE, then update status
	public Optional<Hold> getHoldByTxUuidForUpdate(Connection conn, String txUuid) throws SQLException {
		String sql = "SELECT * FROM holds WHERE tx_uuid = ? FOR UPDATE";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, txUuid);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				Hold h = new Hold(rs.getLong("hold_id"), rs.getString("tx_uuid"), rs.getString("account_number"),
						rs.getObject("card_id") != null ? rs.getInt("card_id") : null,
						rs.getObject("atm_id") != null ? rs.getInt("atm_id") : null, rs.getBigDecimal("amount"),
						rs.getString("status"), rs.getTimestamp("created_at"), rs.getTimestamp("expires_at"),
						rs.getString("created_by_session"), rs.getString("metadata"));
				return Optional.of(h);
			}
		}
		return Optional.empty();
	}

	public boolean updateHoldStatus(Connection conn, String txUuid, String newStatus) throws SQLException {
		String sql = "UPDATE holds SET status = ? WHERE tx_uuid = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, newStatus);
			ps.setString(2, txUuid);
			return ps.executeUpdate() > 0;
		}
	}
}