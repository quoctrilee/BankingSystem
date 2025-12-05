package com.bank.server.service;

import com.bank.server.dao.CardDAO;
import com.bank.server.dao.AccountDAO;
import com.bank.server.model.Card;
import com.bank.server.model.Account;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class CardService {
	public final CardDAO cardDAO = new CardDAO();
	private final AccountDAO accountDAO = new AccountDAO();

	private static final Pattern PIN_PATTERN = Pattern.compile("^\\d{6,}$");
	private static final int CARD_NUMBER_LENGTH = 14;
	private static final SecureRandom random = new SecureRandom();

	// ← THÊM: Verify card + PIN (KHÔNG CẦN AuthService)
	public String verifyCardAndPin(String cardNumber, String pin) {
		try {
			if (cardNumber == null || cardNumber.isEmpty()) {
				return "ERROR|Card number required";
			}
			if (pin == null || pin.isEmpty()) {
				return "ERROR|PIN required";
			}

			Card card = cardDAO.getCardByNumber(cardNumber);
			if (card == null) {
				return "ERROR|Thẻ không tồn tại";
			}

			if (!card.isActive()) {
				return "ERROR|Thẻ đã bị khóa";
			}

			String inputPinHash = hashPin(pin);
			if (!card.getPinHash().equals(inputPinHash)) {
				return "ERROR|Mã PIN không đúng";
			}

			Account account = accountDAO.getAccountById(card.getAccountId());
			if (account == null) {
				return "ERROR|Account not found";
			}

			// ← Return: SUCCESS|cardId|accountId|accountNumber
			return String.format("SUCCESS|%d|%d|%s", card.getCardId(), account.getAccountId(),
					account.getAccountNumber());

		} catch (Exception e) {
			e.printStackTrace();
			return "ERROR|System error: " + e.getMessage();
		}
	}

	public String openCard(int accountId, String pin) throws SQLException {
		if (pin == null || !PIN_PATTERN.matcher(pin).matches()) {
			return "PIN phải là chuỗi số và ít nhất 6 ký tự!";
		}
		String cardNumber;
		int tries = 0;
		do {
			cardNumber = generateCardNumber();
			tries++;
		} while (cardDAO.getCardByNumber(cardNumber) != null && tries < 10);

		if (tries == 10)
			return "Không thể sinh mã thẻ hợp lệ, thử lại!";

		String pinHash;
		try {
			pinHash = hashPin(pin);
		} catch (Exception e) {
			return "Lỗi khi hash PIN!";
		}

		Card card = new Card(0, accountId, cardNumber, pinHash);
		cardDAO.addCard(card);
		return "Mở thẻ thành công! Số thẻ: " + cardNumber;
	}

	public Card getCardByNumber(String cardNumber) throws SQLException {
		return cardDAO.getCardByNumber(cardNumber);
	}

	public Card getCardByAccountId(int accountId) throws SQLException {
		return cardDAO.getCardByAccountId(accountId);
	}

	public boolean isCardActive(String cardNumber) throws SQLException {
		Card card = cardDAO.getCardByNumber(cardNumber);
		return card != null && card.isActive();
	}

	public String deactivateCard(int cardId) throws SQLException {
		boolean success = cardDAO.deactivateCard(cardId);
		return success ? "Khóa thẻ thành công" : "Khóa thẻ thất bại";
	}

	private String generateCardNumber() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < CARD_NUMBER_LENGTH; i++) {
			sb.append(random.nextInt(10));
		}
		return sb.toString();
	}

	public static String hashPin(String pin) throws Exception {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		byte[] bytes = md.digest(pin.getBytes("UTF-8"));
		StringBuilder sb = new StringBuilder();
		for (byte b : bytes)
			sb.append(String.format("%02x", b));
		return sb.toString();
	}
}