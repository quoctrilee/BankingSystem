package com.bank.server.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {
	private int transactionId;
	private String transactionType;
	private String sourceAccountNumber;
	private String destAccountNumber;
	private Integer cardId;
	private Integer atmId;
	private Integer initiatedByUserId;
	private BigDecimal amount;
	private String status;
	private String description;
	private String txUuid;
	private String initiatedSessionId;
	private Timestamp createdAt;
	private Timestamp updatedAt;

	public Transaction() {
	}

	public Transaction(int transactionId, String transactionType, String sourceAccountNumber, String destAccountNumber,
			Integer cardId, Integer atmId, Integer initiatedByUserId, BigDecimal amount, String status,
			String description) {
		this.transactionId = transactionId;
		this.transactionType = transactionType;
		this.sourceAccountNumber = sourceAccountNumber;
		this.destAccountNumber = destAccountNumber;
		this.cardId = cardId;
		this.atmId = atmId;
		this.initiatedByUserId = initiatedByUserId;
		this.amount = amount;
		this.status = status;
		this.description = description;
	}

	public int getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(int transactionId) {
		this.transactionId = transactionId;
	}

	public String getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}

	public String getSourceAccountNumber() {
		return sourceAccountNumber;
	}

	public void setSourceAccountNumber(String sourceAccountNumber) {
		this.sourceAccountNumber = sourceAccountNumber;
	}

	public String getDestAccountNumber() {
		return destAccountNumber;
	}

	public void setDestAccountNumber(String destAccountNumber) {
		this.destAccountNumber = destAccountNumber;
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

	public Integer getInitiatedByUserId() {
		return initiatedByUserId;
	}

	public void setInitiatedByUserId(Integer initiatedByUserId) {
		this.initiatedByUserId = initiatedByUserId;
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	// New fields getters/setters
	public String getTxUuid() {
		return txUuid;
	}

	public void setTxUuid(String txUuid) {
		this.txUuid = txUuid;
	}

	public String getInitiatedSessionId() {
		return initiatedSessionId;
	}

	public void setInitiatedSessionId(String initiatedSessionId) {
		this.initiatedSessionId = initiatedSessionId;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public Timestamp getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Timestamp updatedAt) {
		this.updatedAt = updatedAt;
	}
}