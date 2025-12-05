package com.bank.server.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Account {
	private int accountId;
	private int customerId;
	private String accountNumber;
	private BigDecimal balance;
	private BigDecimal reserved;
	private Timestamp createdAt;

	public Account() {
		this.reserved = BigDecimal.ZERO;
	}

	public Account(int accountId, int customerId, String accountNumber, BigDecimal balance, BigDecimal reserved) {
		this.accountId = accountId;
		this.customerId = customerId;
		this.accountNumber = accountNumber;
		this.balance = balance;
		this.reserved = reserved != null ? reserved : BigDecimal.ZERO;
	}

	// New constructor with createdAt
	public Account(int accountId, int customerId, String accountNumber, BigDecimal balance, BigDecimal reserved,
			Timestamp createdAt) {
		this.accountId = accountId;
		this.customerId = customerId;
		this.accountNumber = accountNumber;
		this.balance = balance;
		this.reserved = reserved != null ? reserved : BigDecimal.ZERO;
		this.createdAt = createdAt;
	}

	// Getters and Setters
	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public BigDecimal getReserved() {
		return reserved != null ? reserved : BigDecimal.ZERO;
	}

	public void setReserved(BigDecimal reserved) {
		this.reserved = reserved != null ? reserved : BigDecimal.ZERO;
	}

	public BigDecimal getReservedAmount() {
		return getReserved();
	}

	public void setReservedAmount(BigDecimal reservedAmount) {
		setReserved(reservedAmount);
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public BigDecimal getAvailableBalance() {
		BigDecimal b = (this.balance != null) ? this.balance : BigDecimal.ZERO;
		BigDecimal r = (this.reserved != null) ? this.reserved : BigDecimal.ZERO;
		return b.subtract(r);
	}
}