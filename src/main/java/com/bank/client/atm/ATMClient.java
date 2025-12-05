package com.bank.client.atm;

import com.bank.client.CardClient;
import com.bank.client.AccountClient;
import com.bank.client.AuthClient;

/**
 * ATM Client - Entry point cho ATM application Chỉ khởi tạo và cung cấp các
 * clients cần thiết KHÔNG xử lý logic, chỉ là launcher
 */
public class ATMClient {
	private static final String SERVER_HOST = "localhost";
	private static final int SERVER_PORT = 9999;

	private CardClient cardClient;
	private AccountClient accountClient;
	private AuthClient authClient;

	public ATMClient() {
		this.cardClient = new CardClient(SERVER_HOST, SERVER_PORT);
		this.accountClient = new AccountClient(SERVER_HOST, SERVER_PORT);
		this.authClient = new AuthClient(SERVER_HOST, SERVER_PORT);
	}

	/**
	 * Entry point - Chạy ATM application
	 */
	public static void main(String[] args) {
		System.out.println("[ATM] Starting ATM System...");
		new ATMFrame();
	}

	// ==================== GETTERS ====================

	public CardClient getCardClient() {
		return cardClient;
	}

	public AccountClient getAccountClient() {
		return accountClient;
	}

	public AuthClient getAuthClient() {
		return authClient;
	}
}