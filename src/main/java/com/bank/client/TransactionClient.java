package com.bank.client;

import java.io.*;
import java.net.Socket;

public class TransactionClient {
	private String host;
	private int port;

	public TransactionClient(String host, int port) {
		this.host = host;
		this.port = port;
	}

	// ← CẬP NHẬT: Thêm sessionId
	public String transfer(String sessionId, String fromAccountNumber, String toAccountNumber, String amount, 
	                      int userId, String description) {
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
			out.println("TRANSFER|" + sessionId + "|" + fromAccountNumber + "|" + toAccountNumber + "|" 
			           + amount + "|" + userId + "|" + description);
			return in.readLine();
		} catch (Exception ex) {
			ex.printStackTrace();
			return "Error: " + ex.getMessage();
		}
	}

	// ← CẬP NHẬT: Thêm sessionId
	public String getTransactionHistoryByAccountId(String sessionId, int accountId) {
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
			out.println("HISTORY_ACCOUNT|" + sessionId + "|" + accountId);
			StringBuilder sb = new StringBuilder();
			String line;
			while ((line = in.readLine()) != null && !line.equals("END")) {
				sb.append(line).append("\n");
			}
			return sb.toString().isEmpty() ? "Chưa có giao dịch nào" : sb.toString();
		} catch (Exception ex) {
			ex.printStackTrace();
			return "Lỗi kết nối: " + ex.getMessage();
		}
	}

	// ← CẬP NHẬT: Thêm sessionId
	public String getTransactionHistoryByCardId(String sessionId, int cardId) {
		try (Socket socket = new Socket(host, port);
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
			out.println("HISTORY_CARD|" + sessionId + "|" + cardId);
			StringBuilder sb = new StringBuilder();
			String line;
			while ((line = in.readLine()) != null && !line.equals("END")) {
				sb.append(line).append("\n");
			}
			return sb.toString().isEmpty() ? "Chưa có giao dịch thẻ nào" : sb.toString();
		} catch (Exception ex) {
			ex.printStackTrace();
			return "Lỗi kết nối: " + ex.getMessage();
		}
	}
}