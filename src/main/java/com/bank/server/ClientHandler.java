package com.bank.server;

import com.bank.server.model.Account;
import com.bank.server.model.Card;
import com.bank.server.model.Customer;
import com.bank.server.model.Session;
import com.bank.server.model.Transaction;
import com.bank.server.service.AccountService;
import com.bank.server.service.AuthService;
import com.bank.server.service.CardService;
import com.bank.server.service.TransactionService;
import com.bank.server.service.SessionService;

import java.io.*;
import java.math.BigDecimal;
import java.net.Socket;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ClientHandler extends Thread {
	private final Socket socket;
	private final AuthService authService;
	private final AccountService accountService = new AccountService();
	private final CardService cardService = new CardService();
	private final TransactionService transactionService = new TransactionService();
	private final SessionService sessionService = new SessionService();
	private final Map<String, Function<String[], String>> commandMap = new HashMap<>();

	public ClientHandler(Socket socket, AuthService authService) {
		this.socket = socket;
		this.authService = authService;
		initCommandMap();
	}

	private void initCommandMap() {
		// Auth commands
		commandMap.put("REGISTER", this::handleRegister);
		commandMap.put("LOGIN", this::handleLogin);
		commandMap.put("LOGOUT", this::handleLogout);
		commandMap.put("CHANGEPASSWORD", this::handleChangePassword);
		commandMap.put("VERIFY_CARD_PIN", this::handleVerifyCardPin);
		commandMap.put("CREATE_ATM_SESSION", this::handleCreateATMSession); // ← THÊM

		// Account commands
		commandMap.put("GET_BALANCE", this::handleGetBalance);
		commandMap.put("GET_ACCOUNT", this::handleGetAccount);

		// Card commands
		commandMap.put("OPEN_CARD", this::handleOpenCard);
		commandMap.put("GET_CARD", this::handleGetCard);
		commandMap.put("GET_CARD_BY_ACCOUNT", this::handleGetCardByAccount);

		// Transaction commands
		commandMap.put("TRANSFER", this::handleTransfer);
		commandMap.put("DEPOSIT", this::handleDeposit);
		commandMap.put("WITHDRAW", this::handleWithdraw);
		commandMap.put("HISTORY_ACCOUNT", this::handleHistoryAccount);
		commandMap.put("HISTORY_CARD", this::handleHistoryCard);
	}

	private String handleCreateATMSession(String[] parts) {
		// CREATE_ATM_SESSION|cardId|accountId|cardNumber|deviceInfo|ipAddress
		if (parts.length != 6) {
			return "ERROR|Invalid data format";
		}
		try {
			int cardId = Integer.parseInt(parts[1]);
			int accountId = Integer.parseInt(parts[2]);
			String cardNumber = parts[3];
			String deviceInfo = parts[4];
			String ipAddress = parts[5];

			Session session = sessionService.createATMSession(cardId, accountId, cardNumber, deviceInfo, ipAddress);

			return "SUCCESS|" + session.getSessionId();

		} catch (Exception ex) {
			ex.printStackTrace();
			return "ERROR|" + ex.getMessage();
		}
	}

	@Override
	public void run() {
		try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
			String line = in.readLine();
			if (line != null) {
				String[] parts = line.split("\\|");
				String command = parts[0].toUpperCase();
				Function<String[], String> handler = commandMap.get(command);
				if (handler != null) {
					String result = handler.apply(parts);
					out.println(result);
				} else {
					out.println("Unknown command");
				}
			} else {
				out.println("No command received");
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				socket.close();
			} catch (Exception ignore) {
			}
		}
	}

	// ==================== AUTH HANDLERS ====================

	private String handleRegister(String[] parts) {
		// REGISTER|name|dob|address|phone|email|identity|accountNumber|password
		if (parts.length != 9)
			return "Invalid register data";
		try {
			Customer customer = new Customer(0, parts[1], Date.valueOf(parts[2]), parts[3], parts[4], parts[5],
					parts[6]);
			return authService.register(customer, parts[7], parts[8]);
		} catch (Exception ex) {
			ex.printStackTrace();
			return "Register failed: " + ex.getMessage();
		}
	}

	private String handleLogin(String[] parts) {
		// LOGIN|phone|password|deviceType|deviceInfo
		if (parts.length < 3)
			return "Invalid login data";
		try {
			String phone = parts[1];
			String password = parts[2];
			String deviceType = parts.length > 3 ? parts[3] : "APP";
			String deviceInfo = parts.length > 4 ? parts[4] : "Unknown";
			String ipAddress = socket.getInetAddress().getHostAddress();

			return authService.login(phone, password, deviceType, deviceInfo, ipAddress);
		} catch (Exception ex) {
			ex.printStackTrace();
			return "Login failed: " + ex.getMessage();
		}
	}

	private String handleLogout(String[] parts) {
		// LOGOUT|sessionId
		if (parts.length != 2)
			return "Invalid logout data";
		try {
			sessionService.logoutSession(parts[1]);
			return "Logout success";
		} catch (Exception ex) {
			ex.printStackTrace();
			return "Logout failed: " + ex.getMessage();
		}
	}

	private String handleChangePassword(String[] parts) {
		// CHANGEPASSWORD|phone|oldPassword|newPassword
		if (parts.length != 4)
			return "Invalid change password data";
		try {
			return authService.changePassword(parts[1], parts[2], parts[3]);
		} catch (Exception ex) {
			ex.printStackTrace();
			return "Change password failed: " + ex.getMessage();
		}
	}

	// ==================== ACCOUNT HANDLERS ====================

	private String handleGetBalance(String[] parts) {
		// GET_BALANCE|sessionId|accountNumber
		if (parts.length != 3)
			return "Invalid data";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired";
			}

			String accountNumber = parts[2];
			BigDecimal bal = accountService.getBalanceByAccountNumber(accountNumber);
			return bal != null ? bal.toPlainString() : "Không tìm thấy tài khoản";
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

	private String handleGetAccount(String[] parts) {
		// GET_ACCOUNT|sessionId|accountId
		if (parts.length != 3)
			return "Invalid data";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired";
			}

			int accountId = Integer.parseInt(parts[2]);
			Account acc = accountService.getAccountById(accountId);
			return acc != null ? acc.getAccountNumber() + "|" + acc.getBalance() : "Không tìm thấy tài khoản";
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

	// ==================== CARD HANDLERS ====================

	private String handleOpenCard(String[] parts) {
		// OPEN_CARD|sessionId|accountId|pin
		if (parts.length != 4)
			return "Invalid data";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired";
			}

			int accountId = Integer.parseInt(parts[2]);
			String pin = parts[3];
			return cardService.openCard(accountId, pin);
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

	private String handleGetCard(String[] parts) {
		// GET_CARD|sessionId|cardNumber
		if (parts.length != 3)
			return "Invalid data";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired";
			}

			Card c = cardService.getCardByNumber(parts[2]);
			return (c != null) ? (c.getCardNumber() + "|" + c.getAccountId()) : "Không tìm thấy thẻ";
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

	private String handleGetCardByAccount(String[] parts) {
		// GET_CARD_BY_ACCOUNT|sessionId|accountId
		if (parts.length != 3)
			return "Invalid data";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired";
			}

			int accountId = Integer.parseInt(parts[2]);
			Card card = cardService.getCardByAccountId(accountId);
			if (card == null)
				return "Không tìm thấy thẻ";
			return card.getCardNumber();
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

	// ==================== TRANSACTION HANDLERS ====================

	private String handleTransfer(String[] parts) {
		// TRANSFER|sessionId|fromAccountNumber|toAccountNumber|amount|userId|description
		if (parts.length < 7)
			return "Invalid data";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired";
			}

			String fromAccountNumber = parts[2];
			String toAccountNumber = parts[3];
			BigDecimal amount = new BigDecimal(parts[4]);
			int userId = Integer.parseInt(parts[5]);
			String desc = parts[6];
			return transactionService.transfer(fromAccountNumber, toAccountNumber, amount, userId, desc);
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

	private String handleDeposit(String[] parts) {
		// DEPOSIT|sessionId|cardNumber|pin|amount|userId|description
		if (parts.length < 7)
			return "Invalid data";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired";
			}

			String cardNumber = parts[2];
			String pin = parts[3];
			BigDecimal amount = new BigDecimal(parts[4]);
			int userId = Integer.parseInt(parts[5]);
			String desc = parts[6];
			return transactionService.depositByCard(cardNumber, pin, amount, null, userId, desc);
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

	private String handleWithdraw(String[] parts) {
		// WITHDRAW|sessionId|cardNumber|pin|amount|userId|description
		if (parts.length < 7)
			return "Invalid data";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired";
			}

			String cardNumber = parts[2];
			String pin = parts[3];
			BigDecimal amount = new BigDecimal(parts[4]);
			int userId = Integer.parseInt(parts[5]);
			String desc = parts[6];
			return transactionService.withdrawByCard(cardNumber, pin, amount, null, userId, desc);
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

	private String handleHistoryAccount(String[] parts) {
		// HISTORY_ACCOUNT|sessionId|accountId
		if (parts.length != 3)
			return "Invalid data\nEND";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired\nEND";
			}

			int accountId = Integer.parseInt(parts[2]);
			Account account = accountService.getAccountById(accountId);
			if (account == null) {
				return "Không tìm thấy tài khoản\nEND";
			}

			List<Transaction> list = transactionService
					.getTransactionHistoryByAccountNumber(account.getAccountNumber());
			StringBuilder sb = new StringBuilder();
			if (list.isEmpty()) {
				sb.append("Chưa có giao dịch nào\n");
			} else {
				for (Transaction t : list) {
					sb.append(formatTransaction(t, account.getAccountNumber())).append("\n");
				}
			}
			sb.append("END");
			return sb.toString();
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage() + "\nEND";
		}
	}

	private String handleVerifyCardPin(String[] parts) {
		// VERIFY_CARD_PIN|cardNumber|pin
		System.out.println("[DEBUG] handleVerifyCardPin called");
		if (parts.length != 3) {
			System.out.println("[DEBUG] Invalid parts length: " + parts.length);
			return "ERROR|Invalid data format";
		}
		try {
			String cardNumber = parts[1];
			String pin = parts[2];
			System.out.println("[DEBUG] Calling cardService.verifyCardAndPin()");
			return cardService.verifyCardAndPin(cardNumber, pin);
		} catch (Exception ex) {
			System.err.println("[ERROR] handleVerifyCardPin exception:");
			ex.printStackTrace();
			return "ERROR|" + ex.getMessage();
		}
	}

	private String handleHistoryCard(String[] parts) {
		// HISTORY_CARD|sessionId|cardId
		if (parts.length != 3)
			return "Invalid data\nEND";
		try {
			// Validate session
			if (!sessionService.validateSession(parts[1])) {
				return "Session invalid or expired\nEND";
			}

			int cardId = Integer.parseInt(parts[2]);
			List<Transaction> list = transactionService.getTransactionHistoryByCardId(cardId);
			StringBuilder sb = new StringBuilder();
			if (list.isEmpty()) {
				sb.append("Chưa có giao dịch thẻ nào\n");
			} else {
				for (Transaction t : list) {
					sb.append(formatCardTransaction(t)).append("\n");
				}
			}
			sb.append("END");
			return sb.toString();
		} catch (Exception e) {
			e.printStackTrace();
			return "Error: " + e.getMessage() + "\nEND";
		}
	}

	// ==================== HELPER METHODS ====================

	private String formatTransaction(Transaction t, String accountNumber) {
		String type = t.getTransactionType();
		String direction = "";

		if ("app_transfer".equals(type)) {
			if (accountNumber.equals(t.getSourceAccountNumber())) {
				direction = "Chuyển đi";
			} else {
				direction = "Nhận về";
			}
		} else if ("DEPOSIT".equals(type)) {
			direction = "Nạp tiền";
		} else if ("WITHDRAW".equals(type)) {
			direction = "Rút tiền";
		}

		return String.format("[%s] %s - Số tiền: %s - %s", direction,
				t.getDescription() != null ? t.getDescription() : "Không có mô tả", t.getAmount().toPlainString(),
				t.getStatus());
	}

	private String formatCardTransaction(Transaction t) {
		String type = t.getTransactionType();
		String typeDisplay = "DEPOSIT".equals(type) ? "Nạp tiền" : "Rút tiền";

		return String.format("[%s] %s - Số tiền: %s - %s", typeDisplay,
				t.getDescription() != null ? t.getDescription() : "Giao dịch ATM", t.getAmount().toPlainString(),
				t.getStatus());
	}

}