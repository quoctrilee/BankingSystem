package com.bank.server.service;

import com.bank.server.dao.TransactionDAO;
import com.bank.server.dao.AccountDAO;
import com.bank.server.model.Transaction;
import com.bank.server.model.Account;
import com.bank.server.model.Card;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import com.bank.server.dao.DBConnection;

public class TransactionService {
	private final TransactionDAO transactionDAO = new TransactionDAO();
	private final AccountService accountService = new AccountService();
	private final CardService cardService = new CardService();
	private final AccountDAO accountDAO = new AccountDAO(); // ← THÊM

	public String transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount, int userId,
			String description) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
			return "Số tiền phải lớn hơn 0";
		if (fromAccountNumber.equals(toAccountNumber))
			return "Không thể chuyển cho chính mình";

		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

// ✅ Check tài khoản đích tồn tại (KHÔNG lấy balance)
			Account toAcc = accountService.getAccountByAccountNumber(toAccountNumber);
			if (toAcc == null) {
				conn.rollback();
				return "Tài khoản đích không tồn tại";
			}

// ✅ Atomic debit
			boolean debitSuccess = accountDAO.applyDebitAtomic(conn, fromAccountNumber, amount);
			if (!debitSuccess) {
				conn.rollback();
				return "Số dư không đủ hoặc tài khoản nguồn không tồn tại";
			}

// ✅ Atomic credit
			boolean creditSuccess = accountDAO.applyCreditAtomic(conn, toAccountNumber, amount);
			if (!creditSuccess) {
				conn.rollback();
				return "Lỗi cộng tiền tài khoản đích";
			}

// Ghi nhận giao dịch
			Transaction tx = new Transaction(0, "app_transfer", fromAccountNumber, toAccountNumber, null, null, userId,
					amount, "SUCCESS", description);
			tx.setTxUuid(UUID.randomUUID().toString());
			tx.setInitiatedSessionId(null);
			transactionDAO.addTransaction(tx);

			conn.commit();
			return "Chuyển khoản thành công";
		} catch (Exception ex) {
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			ex.printStackTrace();
			return "Chuyển khoản thất bại: " + ex.getMessage();
		} finally {
			if (conn != null) {
				try {
					conn.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public String depositByCard(String cardNumber, String pin, BigDecimal amount, Integer atmId, int userId,
			String description) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
			return "Số tiền phải lớn hơn 0";

		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

			Card card = cardService.cardDAO.getCardByNumber(cardNumber);
			if (card == null) {
				conn.rollback();
				return "Thẻ không tồn tại";
			}

			if (!card.isActive()) {
				conn.rollback();
				return "Thẻ đã bị khóa";
			}

			// Kiểm tra PIN
			String pinHash = CardService.hashPin(pin);
			if (!card.getPinHash().equals(pinHash)) {
				conn.rollback();
				return "PIN không đúng";
			}

			Account acc = accountService.getAccountById(card.getAccountId());
			if (acc == null) {
				conn.rollback();
				return "Tài khoản liên kết không tồn tại";
			}

			boolean creditSuccess = accountDAO.applyCreditAtomic(conn, acc.getAccountNumber(), amount);
			if (!creditSuccess) {
				conn.rollback();
				return "Lỗi nạp tiền";
			}

			// Ghi nhận giao dịch
			Transaction tx = new Transaction(0, "DEPOSIT", null, acc.getAccountNumber(), card.getCardId(), atmId,
					userId, amount, "SUCCESS", description);
			tx.setTxUuid(UUID.randomUUID().toString());
			tx.setInitiatedSessionId(null); // ← Session chỉ dùng cho login
			transactionDAO.addTransaction(tx);

			conn.commit();
			return "Nạp tiền thành công";
		} catch (Exception ex) {
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			ex.printStackTrace();
			return "Nạp tiền thất bại: " + ex.getMessage();
		} finally {
			if (conn != null) {
				try {
					conn.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public String withdrawByCard(String cardNumber, String pin, BigDecimal amount, Integer atmId, int userId,
			String description) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
			return "Số tiền phải lớn hơn 0";

		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

			Card card = cardService.cardDAO.getCardByNumber(cardNumber);
			if (card == null) {
				conn.rollback();
				return "Thẻ không tồn tại";
			}

			if (!card.isActive()) {
				conn.rollback();
				return "Thẻ đã bị khóa";
			}

			// Kiểm tra PIN
			String pinHash = CardService.hashPin(pin);
			if (!card.getPinHash().equals(pinHash)) {
				conn.rollback();
				return "PIN không đúng";
			}

			Account acc = accountService.getAccountById(card.getAccountId());
			if (acc == null) {
				conn.rollback();
				return "Tài khoản liên kết không tồn tại";
			}

			// ← SỬA: Dùng applyDebitAtomic() thay vì check rồi update
			boolean debitSuccess = accountDAO.applyDebitAtomic(conn, acc.getAccountNumber(), amount);
			if (!debitSuccess) {
				conn.rollback();
				return "Số dư không đủ";
			}

			// Ghi nhận giao dịch
			Transaction tx = new Transaction(0, "WITHDRAW", acc.getAccountNumber(), null, card.getCardId(), atmId,
					userId, amount, "SUCCESS", description);
			tx.setTxUuid(UUID.randomUUID().toString());
			tx.setInitiatedSessionId(null); // ← Session chỉ dùng cho login
			transactionDAO.addTransaction(tx);

			conn.commit();
			return "Rút tiền thành công";
		} catch (Exception ex) {
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			ex.printStackTrace();
			return "Rút tiền thất bại: " + ex.getMessage();
		} finally {
			if (conn != null) {
				try {
					conn.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public List<Transaction> getTransactionHistoryByAccountNumber(String accountNumber) throws SQLException {
		return transactionDAO.getTransactionsByAccountNumber(accountNumber);
	}

	public List<Transaction> getTransactionHistoryByCardId(int cardId) throws SQLException {
		return transactionDAO.getTransactionsByCardId(cardId);
	}
}