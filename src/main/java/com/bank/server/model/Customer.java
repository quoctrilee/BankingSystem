package com.bank.server.model;

import java.sql.Date;
import java.sql.Timestamp;

public class Customer {
	private int customerId;
	private String name;
	private Date dob;
	private String address;
	private String phone;
	private String email;
	private String identityNumber;
	private Timestamp createdAt;

	public Customer() {
	}

	// Original constructor - preserved
	public Customer(int customerId, String name, Date dob, String address, String phone, String email,
			String identityNumber) {
		this.customerId = customerId;
		this.name = name;
		this.dob = dob;
		this.address = address;
		this.phone = phone;
		this.email = email;
		this.identityNumber = identityNumber;
	}

	// New constructor with createdAt
	public Customer(int customerId, String name, Date dob, String address, String phone, String email,
			String identityNumber, Timestamp createdAt) {
		this.customerId = customerId;
		this.name = name;
		this.dob = dob;
		this.address = address;
		this.phone = phone;
		this.email = email;
		this.identityNumber = identityNumber;
		this.createdAt = createdAt;
	}

	// Getters and Setters
	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Date getDob() {
		return dob;
	}

	public void setDob(Date dob) {
		this.dob = dob;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getIdentityNumber() {
		return identityNumber;
	}

	public void setIdentityNumber(String identityNumber) {
		this.identityNumber = identityNumber;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}
}