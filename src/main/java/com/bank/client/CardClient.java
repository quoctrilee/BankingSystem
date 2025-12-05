package com.bank.client;

import java.io.*;
import java.net.Socket;

public class CardClient {
	private String host;
	private int port;

	public CardClient(String host, int port) {
		this.host = host;
		this.port = port;
	}

	// ==================== ATM SESSION MANAGEMENT ====================

	/**
	 * Verify card + PIN (cho ATM login)
	 * 
	 * @return SUCCESS|cardId|accountId|accountNumber hoặc ERROR|message
	 */
	public String[] verifyCardAndPin(String cardNumber, String pin) {
		System.out.println("[CARD] Verifying card: " + maskCard(cardNumber));
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

			String request = "VERIFY_CARD_PIN|" + cardNumber + "|" + pin;
			out.println(request);

			String response = in.readLine();
			System.out.println("[CARD] Verify response: " + response);

			if (response == null)
				return new String[] { "ERROR", "No response from server" };
			return response.split("\\|");

		} catch (IOException ex) {
			System.err.println("[CARD ERROR] verifyCardAndPin: " + ex.getMessage());
			ex.printStackTrace();
			return new String[] { "ERROR", "Connection failed: " + ex.getMessage() };
		}
	}

	/**
	 * Tạo ATM session (sau khi verify card thành công)
	 * 
	 * @return SUCCESS|sessionId hoặc ERROR|message
	 */
	public String[] createATMSession(int cardId, int accountId, String cardNumber, String deviceInfo,
			String ipAddress) {
		System.out.println("[CARD] Creating ATM session for card: " + maskCard(cardNumber));
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

			// Format: CREATE_ATM_SESSION|cardId|accountId|cardNumber|deviceInfo|ipAddress
			String request = String.format("CREATE_ATM_SESSION|%d|%d|%s|%s|%s", cardId, accountId, cardNumber,
					deviceInfo, ipAddress);
			out.println(request);

			String response = in.readLine();
			System.out.println("[CARD] Session response: " + response);

			if (response == null)
				return new String[] { "ERROR", "No response from server" };
			return response.split("\\|");

		} catch (IOException ex) {
			System.err.println("[CARD ERROR] createATMSession: " + ex.getMessage());
			ex.printStackTrace();
			return new String[] { "ERROR", "Connection failed: " + ex.getMessage() };
		}
	}

	// ==================== ATM TRANSACTIONS (Card-based) ====================

	/**
	 * Rút tiền qua thẻ ATM
	 */
	public String withdrawByCard(String sessionId, String cardNumber, String pin, String amount, int userId,
			String description) {
		System.out.println("[CARD] Withdraw request: " + amount);
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

			// Format: WITHDRAW|sessionId|cardNumber|pin|amount|userId|description
			String request = String.format("WITHDRAW|%s|%s|%s|%s|%d|%s", sessionId, cardNumber, pin, amount, userId,
					description);
			out.println(request);

			String response = in.readLine();
			System.out.println("[CARD] Withdraw response: " + response);

			return response != null ? response : "ERROR|No response";

		} catch (IOException ex) {
			System.err.println("[CARD ERROR] withdrawByCard: " + ex.getMessage());
			return "ERROR|" + ex.getMessage();
		}
	}

	/**
	 * Nạp tiền qua thẻ ATM
	 */
	public String depositByCard(String sessionId, String cardNumber, String pin, String amount, int userId,
			String description) {
		System.out.println("[CARD] Deposit request: " + amount);
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

			// Format: DEPOSIT|sessionId|cardNumber|pin|amount|userId|description
			String request = String.format("DEPOSIT|%s|%s|%s|%s|%d|%s", sessionId, cardNumber, pin, amount, userId,
					description);
			out.println(request);

			String response = in.readLine();
			System.out.println("[CARD] Deposit response: " + response);

			return response != null ? response : "ERROR|No response";

		} catch (IOException ex) {
			System.err.println("[CARD ERROR] depositByCard: " + ex.getMessage());
			return "ERROR|" + ex.getMessage();
		}
	}

	// ==================== CARD OPERATIONS (for APP) ====================

	/**
	 * Mở thẻ mới (từ APP)
	 */
	public String openCard(String sessionId, int accountId, String pin) {
		System.out.println("[CARD] Open card for account: " + accountId);
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

			out.println("OPEN_CARD|" + sessionId + "|" + accountId + "|" + pin);
			String response = in.readLine();
			System.out.println("[CARD] Open card response: " + response);

			return response != null ? response : "ERROR|No response";

		} catch (IOException ex) {
			System.err.println("[CARD ERROR] openCard: " + ex.getMessage());
			return "ERROR|" + ex.getMessage();
		}
	}

	/**
	 * Lấy thông tin thẻ theo số thẻ (từ APP)
	 */
	public String getCardByNumber(String sessionId, String cardNumber) {
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

			out.println("GET_CARD|" + sessionId + "|" + cardNumber);
			return in.readLine();

		} catch (IOException ex) {
			System.err.println("[CARD ERROR] getCardByNumber: " + ex.getMessage());
			return "ERROR|" + ex.getMessage();
		}
	}

	/**
	 * Lấy thông tin thẻ theo accountId (từ APP)
	 */
	public String getCardByAccountId(String sessionId, int accountId) {
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

			out.println("GET_CARD_BY_ACCOUNT|" + sessionId + "|" + accountId);
			return in.readLine();

		} catch (IOException ex) {
			System.err.println("[CARD ERROR] getCardByAccountId: " + ex.getMessage());
			return "ERROR|" + ex.getMessage();
		}
	}

	// ==================== HELPER METHODS ====================

	/**
	 * Mask card number để log an toàn
	 */
	private String maskCard(String cardNumber) {
		if (cardNumber == null || cardNumber.length() < 8) {
			return "****";
		}
		return cardNumber.substring(0, 4) + "****" + cardNumber.substring(cardNumber.length() - 4);
	}
}