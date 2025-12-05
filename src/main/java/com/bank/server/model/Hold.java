package com.bank.server.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Hold {
	private long holdId;
	private String txUuid;
	private String accountNumber;
	private Integer cardId;
	private Integer atmId;
	private BigDecimal amount;
	private String status; // HELD, SETTLED, RELEASED, EXPIRED
	private Timestamp createdAt;
	private Timestamp expiresAt;
	private String createdBySession;
	private String metadata;

	public Hold() {
	}

	public Hold(long holdId, String txUuid, String accountNumber, Integer cardId, Integer atmId, BigDecimal amount,
			String status, Timestamp createdAt, Timestamp expiresAt, String createdBySession, String metadata) {
		this.holdId = holdId;
		this.txUuid = txUuid;
		this.accountNumber = accountNumber;
		this.cardId = cardId;
		this.atmId = atmId;
		this.amount = amount;
		this.status = status;
		this.createdAt = createdAt;
		this.expiresAt = expiresAt;
		this.createdBySession = createdBySession;
		this.metadata = metadata;
	}

	// Getters / Setters
	public long getHoldId() {
		return holdId;
	}

	public void setHoldId(long holdId) {
		this.holdId = holdId;
	}

	public String getTxUuid() {
		return txUuid;
	}

	public void setTxUuid(String txUuid) {
		this.txUuid = txUuid;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public Integer getCardId() {
		return cardId;
	}

	public void setCardId(Integer cardId) {
		this.cardId = cardId;
	}

	public Integer getAtmId() {
		return atmId;
	}

	public void setAtmId(Integer atmId) {
		this.atmId = atmId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public Timestamp getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(Timestamp expiresAt) {
		this.expiresAt = expiresAt;
	}

	public String getCreatedBySession() {
		return createdBySession;
	}

	public void setCreatedBySession(String createdBySession) {
		this.createdBySession = createdBySession;
	}

	public String getMetadata() {
		return metadata;
	}

	public void setMetadata(String metadata) {
		this.metadata = metadata;
	}
}