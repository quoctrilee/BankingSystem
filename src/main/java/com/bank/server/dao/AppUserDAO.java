package com.bank.server.dao;

import com.bank.server.model.AppUser;
import java.sql.*;

public class AppUserDAO {
	public AppUser getUserByPhone(String loginPhone) {
		System.out.println("[DEBUG] getUserByPhone: " + loginPhone);
		String sql = "SELECT * FROM App_User WHERE login_phone = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, loginPhone);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				return new AppUser(rs.getInt("user_id"), rs.getInt("customer_id"), rs.getString("login_phone"),
						rs.getString("password_hash"));
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] getUserByPhone: " + e.getMessage());
			e.printStackTrace();
		}
		return null;
	}

	public AppUser getUserById(int userId) {
		System.out.println("[DEBUG] getUserById: " + userId);
		String sql = "SELECT * FROM App_User WHERE user_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, userId);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				return new AppUser(rs.getInt("user_id"), rs.getInt("customer_id"), rs.getString("login_phone"),
						rs.getString("password_hash"));
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] getUserById: " + e.getMessage());
			e.printStackTrace();
		}
		return null;
	}

	public boolean insertUser(AppUser user) {
		System.out.println("[DEBUG] insertUser: " + user.getLoginPhone());
		String sql = "INSERT INTO App_User (customer_id, login_phone, password_hash) VALUES (?, ?, ?)";
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			stmt.setInt(1, user.getCustomerId());
			stmt.setString(2, user.getLoginPhone());
			stmt.setString(3, user.getPasswordHash());
			int affectedRows = stmt.executeUpdate();
			if (affectedRows > 0) {
				ResultSet rs = stmt.getGeneratedKeys();
				if (rs.next()) {
					user.setUserId(rs.getInt(1));
				}
				return true;
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] insertUser: " + e.getMessage());
			e.printStackTrace();
		}
		return false;
	}

	public boolean updatePassword(int userId, String newPasswordHash) {
		System.out.println("[DEBUG] updatePassword: " + userId);
		String sql = "UPDATE App_User SET password_hash = ? WHERE user_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, newPasswordHash);
			stmt.setInt(2, userId);
			return stmt.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("[ERROR] updatePassword: " + e.getMessage());
			e.printStackTrace();
		}
		return false;
	}

	public boolean deleteUser(int userId) {
		System.out.println("[DEBUG] deleteUser: " + userId);
		String sql = "DELETE FROM App_User WHERE user_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, userId);
			return stmt.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("[ERROR] deleteUser: " + e.getMessage());
			e.printStackTrace();
		}
		return false;
	}

	// Note: this method now accepts a Connection parameter (consistent with other
	// *WithConnection helpers)
	public boolean insertUserWithConnection(Connection conn, AppUser user) throws SQLException {
		System.out.println("[DEBUG] insertUserWithConnection: " + user.getLoginPhone());
		String sql = "INSERT INTO App_User (customer_id, login_phone, password_hash) VALUES (?, ?, ?)";
		try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			stmt.setInt(1, user.getCustomerId());
			stmt.setString(2, user.getLoginPhone());
			stmt.setString(3, user.getPasswordHash());
			int affectedRows = stmt.executeUpdate();
			if (affectedRows > 0) {
				ResultSet rs = stmt.getGeneratedKeys();
				if (rs.next()) {
					user.setUserId(rs.getInt(1));
				}
				return true;
			}
		}
		return false;
	}
}