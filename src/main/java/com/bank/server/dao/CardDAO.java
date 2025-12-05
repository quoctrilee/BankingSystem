package com.bank.server.dao;

import com.bank.server.model.Card;
import java.sql.*;

public class CardDAO {

	public void addCard(Card card) throws SQLException {
		System.out.println("[DEBUG] addCard: " + card.getCardNumber());
		// ← CẬP NHẬT: is_active có default = 1 trong DB, không cần INSERT
		String sql = "INSERT INTO Card(account_id, card_number, pin_hash) VALUES (?, ?, ?)";
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			stmt.setInt(1, card.getAccountId());
			stmt.setString(2, card.getCardNumber());
			stmt.setString(3, card.getPinHash());
			stmt.executeUpdate();
			ResultSet rs = stmt.getGeneratedKeys();
			if (rs.next()) {
				card.setCardId(rs.getInt(1));
			}
		}
	}

	public Card getCardByNumber(String cardNumber) throws SQLException {
		System.out.println("[DEBUG] getCardByNumber: " + cardNumber);
		String sql = "SELECT * FROM Card WHERE card_number = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, cardNumber);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				// ← CẬP NHẬT: Thêm created_at và is_active
				return new Card(rs.getInt("card_id"), rs.getInt("account_id"), rs.getString("card_number"),
						rs.getString("pin_hash"), rs.getTimestamp("created_at"), // ← THÊM
						rs.getBoolean("is_active") // ← THÊM
				);
			}
		}
		return null;
	}

	public Card getCardByAccountId(int accountId) throws SQLException {
		System.out.println("[DEBUG] getCardByAccountId: " + accountId);
		String sql = "SELECT * FROM Card WHERE account_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, accountId);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				// ← CẬP NHẬT: Thêm created_at và is_active
				return new Card(rs.getInt("card_id"), rs.getInt("account_id"), rs.getString("card_number"),
						rs.getString("pin_hash"), rs.getTimestamp("created_at"), // ← THÊM
						rs.getBoolean("is_active") // ← THÊM
				);
			}
		}
		return null;
	}

	// ← THÊM method mới: Deactivate card
	public boolean deactivateCard(int cardId) throws SQLException {
		System.out.println("[DEBUG] deactivateCard: " + cardId);
		String sql = "UPDATE Card SET is_active = 0 WHERE card_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, cardId);
			return stmt.executeUpdate() > 0;
		}
	}
}