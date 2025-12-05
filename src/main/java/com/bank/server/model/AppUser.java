package com.bank.server.model;

public class AppUser {
	private int userId;
	private int customerId;
	private String loginPhone;
	private String passwordHash;

	public AppUser() {
	}

	public AppUser(int userId, int customerId, String loginPhone, String passwordHash) {
		this.userId = userId;
		this.customerId = customerId;
		this.loginPhone = loginPhone;
		this.passwordHash = passwordHash;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getLoginPhone() {
		return loginPhone;
	}

	public void setLoginPhone(String loginPhone) {
		this.loginPhone = loginPhone;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

}