package com.bank.server.dao;

import com.bank.server.model.Transaction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
	public void addTransaction(Transaction transaction) throws SQLException {
		System.out.println(
				"[DEBUG] addTransaction: " + transaction.getTransactionType() + " | amount=" + transaction.getAmount());
		String sql = "INSERT INTO Transaction(tx_uuid, transaction_type, source_account_number, dest_account_number, "
				+ "card_id, atm_id, initiated_by_user_id, initiated_session_id, amount, status, description) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, transaction.getTxUuid()); // ← THÊM
			stmt.setString(2, transaction.getTransactionType());
			stmt.setString(3, transaction.getSourceAccountNumber());
			stmt.setString(4, transaction.getDestAccountNumber());
			stmt.setObject(5, transaction.getCardId(), java.sql.Types.INTEGER);
			stmt.setObject(6, transaction.getAtmId(), java.sql.Types.INTEGER);
			stmt.setObject(7, transaction.getInitiatedByUserId(), java.sql.Types.INTEGER);
			stmt.setString(8, transaction.getInitiatedSessionId()); // ← THÊM
			stmt.setBigDecimal(9, transaction.getAmount());
			stmt.setString(10, transaction.getStatus());
			stmt.setString(11, transaction.getDescription());
			stmt.executeUpdate();
		}
	}

	public List<Transaction> getTransactionsByAccountNumber(String accountNumber) throws SQLException {
		System.out.println("[DEBUG] getTransactionsByAccountNumber: " + accountNumber);
		List<Transaction> list = new ArrayList<>();
		String sql = "SELECT * FROM Transaction WHERE source_account_number = ? OR dest_account_number = ? ORDER BY transaction_id DESC";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, accountNumber);
			stmt.setString(2, accountNumber);
			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				list.add(mapTransaction(rs));
			}
		}
		return list;
	}

	public List<Transaction> getTransactionsByCardId(int cardId) throws SQLException {
		System.out.println("[DEBUG] getTransactionsByCardId: " + cardId);
		List<Transaction> list = new ArrayList<>();
		String sql = "SELECT * FROM Transaction WHERE card_id = ? ORDER BY transaction_id DESC";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, cardId);
			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				list.add(mapTransaction(rs));
			}
		}
		return list;
	}

	private Transaction mapTransaction(ResultSet rs) throws SQLException {
		Transaction t = new Transaction(rs.getInt("transaction_id"), rs.getString("transaction_type"),
				rs.getString("source_account_number"), rs.getString("dest_account_number"),
				(Integer) rs.getObject("card_id"), (Integer) rs.getObject("atm_id"),
				(Integer) rs.getObject("initiated_by_user_id"), rs.getBigDecimal("amount"), rs.getString("status"),
				rs.getString("description"));
		// ← THÊM: Set các trường mới
		t.setTxUuid(rs.getString("tx_uuid"));
		t.setInitiatedSessionId(rs.getString("initiated_session_id"));
		t.setCreatedAt(rs.getTimestamp("created_at"));
		t.setUpdatedAt(rs.getTimestamp("updated_at"));
		return t;
	}
}