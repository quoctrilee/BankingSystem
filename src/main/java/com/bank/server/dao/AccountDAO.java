package com.bank.server.dao;

import com.bank.server.model.Account;
import java.math.BigDecimal;
import java.sql.*;

public class AccountDAO {
	public void addAccount(Account account) throws SQLException {
		System.out.println("[DEBUG] addAccount: " + account.getAccountNumber());
		String sql = "INSERT INTO Account(customer_id, account_number, balance) VALUES (?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, account.getCustomerId());
			stmt.setString(2, account.getAccountNumber());
			stmt.setBigDecimal(3, account.getBalance());
			stmt.executeUpdate();
		}
	}

	public Account getAccountByCustomerId(int customerId) throws SQLException {
		System.out.println("[DEBUG] getAccountByCustomerId: " + customerId);
		String sql = "SELECT * FROM Account WHERE customer_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, customerId);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				// ← SỬA: Dùng constructor cũ + setter
				Account account = new Account(rs.getInt("account_id"), rs.getInt("customer_id"),
						rs.getString("account_number"), rs.getBigDecimal("balance"), rs.getBigDecimal("reserved"));
				account.setCreatedAt(rs.getTimestamp("created_at")); // ← Dùng setter
				return account;
			}
		}
		return null;
	}

	public Account getAccountById(int accountId) throws SQLException {
		System.out.println("[DEBUG] getAccountById: " + accountId);
		String sql = "SELECT * FROM Account WHERE account_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, accountId);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				Account account = new Account(rs.getInt("account_id"), rs.getInt("customer_id"),
						rs.getString("account_number"), rs.getBigDecimal("balance"), rs.getBigDecimal("reserved"));
				account.setCreatedAt(rs.getTimestamp("created_at"));
				return account;
			}
		}
		return null;
	}

	public Account getAccountByAccountNumber(String accountNumber) throws SQLException {
		System.out.println("[DEBUG] getAccountByAccountNumber: " + accountNumber);
		String sql = "SELECT * FROM Account WHERE account_number = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, accountNumber);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				Account account = new Account(rs.getInt("account_id"), rs.getInt("customer_id"),
						rs.getString("account_number"), rs.getBigDecimal("balance"), rs.getBigDecimal("reserved"));
				account.setCreatedAt(rs.getTimestamp("created_at"));
				return account;
			}
		}
		return null;
	}

	public void updateAccountBalance(String accountNumber, java.math.BigDecimal newBalance) throws SQLException {
		System.out.println("[DEBUG] updateAccountBalance: " + accountNumber + " | newBalance=" + newBalance);
		String sql = "UPDATE Account SET balance = ? WHERE account_number = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setBigDecimal(1, newBalance);
			stmt.setString(2, accountNumber);
			stmt.executeUpdate();
		}
	}

	// ✅ THÊM: Update balance trong transaction
	public void updateAccountBalanceWithConnection(Connection conn, String accountNumber, BigDecimal newBalance)
			throws SQLException {
		System.out.println("[DEBUG] updateAccountBalanceWithConnection: " + accountNumber);
		String sql = "UPDATE Account SET balance = ? WHERE account_number = ?";
		try (PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setBigDecimal(1, newBalance);
			stmt.setString(2, accountNumber);
			stmt.executeUpdate();
		}
	}

	// ✅ THÊM: Atomic credit (cộng tiền an toàn)
	public boolean applyCreditAtomic(Connection conn, String accountNumber, BigDecimal amount) throws SQLException {
		String sql = "UPDATE Account SET balance = balance + ? WHERE account_number = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setBigDecimal(1, amount);
			ps.setString(2, accountNumber);
			int updated = ps.executeUpdate();
			return updated == 1;
		}
	}
	
	

	public void deleteAccount(int accountId) throws SQLException {
		System.out.println("[DEBUG] deleteAccount: " + accountId);
		String sql = "DELETE FROM Account WHERE account_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, accountId);
			stmt.executeUpdate();
		}
	}

	public boolean isAccountNumberExists(String accNum) throws SQLException {
		System.out.println("[DEBUG] isAccountNumberExists: " + accNum);
		String sql = "SELECT 1 FROM Account WHERE account_number = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, accNum);
			ResultSet rs = ps.executeQuery();
			return rs.next();
		}
	}

	public void addAccountWithConnection(Connection conn, Account account) throws SQLException {
		System.out.println("[DEBUG] addAccountWithConnection: " + account.getAccountNumber());
		String sql = "INSERT INTO Account(customer_id, account_number, balance) VALUES (?, ?, ?)";
		try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			stmt.setInt(1, account.getCustomerId());
			stmt.setString(2, account.getAccountNumber());
			stmt.setBigDecimal(3, account.getBalance());
			stmt.executeUpdate();

			// ← LẤY auto-generated accountId
			ResultSet rs = stmt.getGeneratedKeys();
			if (rs.next()) {
				account.setAccountId(rs.getInt(1));
			}
		}
	}

	// ✅ THÊM: Check duplicate với Connection
	public boolean isAccountNumberExistsWithConnection(Connection conn, String accNum) throws SQLException {
		System.out.println("[DEBUG] isAccountNumberExistsWithConnection: " + accNum);
		String sql = "SELECT 1 FROM Account WHERE account_number = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, accNum);
			ResultSet rs = ps.executeQuery();
			return rs.next();
		}
	}

	public boolean tryReserve(String accountNumber, BigDecimal amount) throws SQLException {
		String sql = "UPDATE Account SET reserved = reserved + ? WHERE account_number = ? AND (balance - reserved) >= ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setBigDecimal(1, amount);
			ps.setString(2, accountNumber);
			ps.setBigDecimal(3, amount);
			int updated = ps.executeUpdate();
			return updated == 1;
		}
	}

	public boolean releaseReserved(String accountNumber, BigDecimal amount) throws SQLException {
		String sql = "UPDATE Account SET reserved = GREATEST(reserved - ?, 0) WHERE account_number = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setBigDecimal(1, amount);
			ps.setString(2, accountNumber);
			int updated = ps.executeUpdate();
			return updated >= 0;
		}
	}

	public boolean applyDebitAtomic(Connection conn, String accountNumber, BigDecimal amount) throws SQLException {
		String sql = "UPDATE Account SET balance = balance - ?, reserved = GREATEST(reserved - ?, 0) "
				+ "WHERE account_number = ? AND (balance - 0) >= ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setBigDecimal(1, amount);
			ps.setBigDecimal(2, amount);
			ps.setString(3, accountNumber);
			ps.setBigDecimal(4, amount);
			int updated = ps.executeUpdate();
			return updated == 1;
		}
	}
}