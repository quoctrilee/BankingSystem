package com.bank.server.service;

import com.bank.server.dao.*;
import com.bank.server.model.*;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class AuthService {
	private static final int MIN_PASSWORD_LENGTH = 8;
	private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{9,10}$");

	private final CustomerDAO customerDAO = new CustomerDAO();
	private final AccountDAO accountDAO = new AccountDAO();
	private final AppUserDAO userDAO = new AppUserDAO();
	private final CardDAO cardDAO = new CardDAO();
	private final SessionService sessionService = new SessionService(); // ← THÊM

	public String register(Customer customer, String accountNumber, String rawPassword) {
		// ✅ Validation không đổi
		if (customer == null || accountNumber == null || rawPassword == null)
			return "Input cannot be null";
		if (customer.getName() == null || customer.getPhone() == null || customer.getEmail() == null
				|| customer.getIdentityNumber() == null)
			return "Required fields missing";
		if (!PHONE_PATTERN.matcher(customer.getPhone()).matches())
			return "Invalid phone format";
		if (rawPassword.length() < MIN_PASSWORD_LENGTH)
			return "Password too short";
		if (accountNumber.length() < 8)
			return "Account number too short";

		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false); // ← BẮT ĐẦU TRANSACTION

			// ✅ Check duplicates TRONG transaction
			if (customerDAO.isCustomerPhoneExistsWithConnection(conn, customer.getPhone())) {
				return "Phone already exists";
			}
			if (customerDAO.isCustomerEmailExistsWithConnection(conn, customer.getEmail())) {
				return "Email already exists";
			}
			if (customerDAO.isIdentityNumberExistsWithConnection(conn, customer.getIdentityNumber())) {
				return "Identity number already exists";
			}
			if (accountDAO.isAccountNumberExistsWithConnection(conn, accountNumber)) {
				return "Account number already exists";
			}

			// ✅ Insert Customer (tự động set customerId vào object)
			customerDAO.addCustomerWithConnection(conn, customer);
			int customerId = customer.getCustomerId();

			if (customerId == 0) {
				conn.rollback();
				return "Failed to create customer";
			}

			// ✅ Insert Account (tự động set accountId vào object)
			Account account = new Account(0, customerId, accountNumber, BigDecimal.ZERO, BigDecimal.ZERO);
			accountDAO.addAccountWithConnection(conn, account);

			if (account.getAccountId() == 0) {
				conn.rollback();
				return "Failed to create account";
			}

			// ✅ Insert AppUser
			String passwordHash = hashPassword(rawPassword);
			AppUser user = new AppUser(0, customerId, customer.getPhone(), passwordHash);
			boolean userOk = userDAO.insertUserWithConnection(conn, user);

			if (!userOk) {
				conn.rollback();
				return "Failed to create user";
			}

			conn.commit(); // ← COMMIT TRANSACTION
			return "Register success";

		} catch (Exception ex) {
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			ex.printStackTrace();
			return "Register failed: " + ex.getMessage();
		} finally {
			if (conn != null) {
				try {
					conn.setAutoCommit(true);
					conn.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}

	// ← CẬP NHẬT: Thêm deviceType, deviceInfo, ipAddress
	public String login(String loginPhone, String rawPassword, String deviceType, String deviceInfo, String ipAddress) {
		if (loginPhone != null)
			loginPhone = loginPhone.trim();
		if (rawPassword != null)
			rawPassword = rawPassword.trim();
		if (loginPhone == null || rawPassword == null)
			return "Phone and password must not be null";
		if (!PHONE_PATTERN.matcher(loginPhone).matches())
			return "Invalid phone format";
		if (rawPassword.length() < MIN_PASSWORD_LENGTH)
			return "Password too short";

		AppUser user = userDAO.getUserByPhone(loginPhone);
		if (user == null)
			return "User not found";
		try {
			String hash = hashPassword(rawPassword);
			if (user.getPasswordHash().equals(hash)) {
				int userId = user.getUserId();
				int customerId = user.getCustomerId();

				Account account = accountDAO.getAccountByCustomerId(customerId);
				int accountId = account != null ? account.getAccountId() : -1;
				String accountNumber = (account != null) ? account.getAccountNumber() : "";

				Card card = null;
				int cardId = -1;
				if (accountId != -1) {
					card = cardDAO.getCardByAccountId(accountId);
					cardId = (card != null) ? card.getCardId() : -1;
				}

				Customer customer = customerDAO.getCustomerById(customerId);
				String customerName = (customer != null) ? customer.getName() : "";

				// ← THÊM: Tạo session mới (revoke session cũ tự động)
				Session session = sessionService.createSession(userId, deviceType, deviceInfo, ipAddress);

				return "LOGIN_SUCCESS|" + userId + "|" + accountId + "|" + cardId + "|" + customerName + "|"
						+ accountNumber + "|" + session.getSessionId(); // ← THÊM sessionId
			} else {
				System.out.println("[DEBUG] Wrong password for phone: " + loginPhone);
				return "Wrong password";
			}
		} catch (Exception e) {
			return "Login error: " + e.getMessage();
		}
	}

	public String changePassword(String loginPhone, String oldPassword, String newPassword) {
		if (loginPhone == null || oldPassword == null || newPassword == null)
			return "Fields must not be null";
		if (!PHONE_PATTERN.matcher(loginPhone).matches())
			return "Invalid phone format";
		if (newPassword.length() < MIN_PASSWORD_LENGTH)
			return "New password too short";
		if (oldPassword.equals(newPassword))
			return "Password must be different";

		AppUser user = userDAO.getUserByPhone(loginPhone);
		if (user == null)
			return "User not found";
		try {
			String oldHash = hashPassword(oldPassword);
			if (!user.getPasswordHash().equals(oldHash))
				return "Old password incorrect";
			String newHash = hashPassword(newPassword);
			boolean success = userDAO.updatePassword(user.getUserId(), newHash);
			return success ? "Change password success" : "Change password failed";
		} catch (Exception e) {
			return "Change password error: " + e.getMessage();
		}
	}

	public static String hashPassword(String password) throws Exception {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		byte[] bytes = md.digest(password.getBytes("UTF-8"));
		StringBuilder sb = new StringBuilder();
		for (byte b : bytes)
			sb.append(String.format("%02x", b));
		return sb.toString();
	}
}