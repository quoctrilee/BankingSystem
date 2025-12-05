package com.bank.server.model;

import java.sql.Timestamp;

public class Card {
	private int cardId;
	private int accountId;
	private String cardNumber;
	private String pinHash;
	private Timestamp createdAt;
	private boolean isActive;

	public Card() {
		this.isActive = true;
	}

	// Original constructor - preserved
	public Card(int cardId, int accountId, String cardNumber, String pinHash) {
		this.cardId = cardId;
		this.accountId = accountId;
		this.cardNumber = cardNumber;
		this.pinHash = pinHash;
		this.isActive = true;
	}

	// New constructor with createdAt and isActive
	public Card(int cardId, int accountId, String cardNumber, String pinHash, Timestamp createdAt, boolean isActive) {
		this.cardId = cardId;
		this.accountId = accountId;
		this.cardNumber = cardNumber;
		this.pinHash = pinHash;
		this.createdAt = createdAt;
		this.isActive = isActive;
	}

	// Getters and Setters
	public int getCardId() {
		return cardId;
	}

	public void setCardId(int cardId) {
		this.cardId = cardId;
	}

	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	public String getPinHash() {
		return pinHash;
	}

	public void setPinHash(String pinHash) {
		this.pinHash = pinHash;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean active) {
		isActive = active;
	}
}