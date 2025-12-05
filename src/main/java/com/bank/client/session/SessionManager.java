package com.bank.client.session;

public class SessionManager {
	private static SessionManager instance;

	private String sessionId;
	private int userId;
	private int accountId;
	private int cardId;
	private String customerName;
	private String accountNumber;
	private String deviceType; // "APP" hoặc "ATM"

	// ATM specific
	private String cardNumber;

	private SessionManager() {
	}

	public static SessionManager getInstance() {
		if (instance == null) {
			instance = new SessionManager();
		}
		return instance;
	}

	// ← APP Login
	public void setAppSession(String sessionId, int userId, int accountId, int cardId, String customerName,
			String accountNumber) {
		this.sessionId = sessionId;
		this.userId = userId;
		this.accountId = accountId;
		this.cardId = cardId;
		this.customerName = customerName;
		this.accountNumber = accountNumber;
		this.deviceType = "APP";
	}

	// ← ATM Login
	public void setATMSession(String sessionId, String cardNumber, int accountId, int cardId, String accountNumber) {
		this.sessionId = sessionId;
		this.cardNumber = cardNumber;
		this.userId = -1; // ← ĐÚNG: ATM không có userId → -1
		this.accountId = accountId;
		this.cardId = cardId;
		this.accountNumber = accountNumber;
		this.deviceType = "ATM";
	}

	public void clearSession() {
		this.sessionId = null;
		this.userId = -1;
		this.accountId = -1;
		this.cardId = -1;
		this.customerName = null;
		this.accountNumber = null;
		this.cardNumber = null;
		this.deviceType = null;
	}

	public boolean isLoggedIn() {
		return sessionId != null && !sessionId.isEmpty();
	}

	public boolean isAppSession() {
		return "APP".equals(deviceType);
	}

	public boolean isATMSession() {
		return "ATM".equals(deviceType);
	}

	public String getSessionId() {
		return sessionId;
	}

	public int getUserId() {
		return userId;
	}

	public int getAccountId() {
		return accountId;
	}

	public int getCardId() {
		return cardId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public String getDeviceType() {
		return deviceType;
	}
}