package com.bank.server.dao;

import com.bank.server.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
	public void addCustomer(Customer customer) throws SQLException {
		System.out.println("[DEBUG] addCustomer: " + customer.getName());
		String sql = "INSERT INTO Customer(name, dob, address, phone, email, identity_number) VALUES (?, ?, ?, ?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, customer.getName());
			stmt.setDate(2, customer.getDob());
			stmt.setString(3, customer.getAddress());
			stmt.setString(4, customer.getPhone());
			stmt.setString(5, customer.getEmail());
			stmt.setString(6, customer.getIdentityNumber());
			stmt.executeUpdate();
		}
	}

	public Customer getCustomerById(int id) throws SQLException {
		System.out.println("[DEBUG] getCustomerById: " + id);
		// ← CẬP NHẬT: Thêm created_at vào SELECT
		String sql = "SELECT * FROM Customer WHERE customer_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, id);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				// ← CẬP NHẬT: Thêm rs.getTimestamp("created_at")
				return new Customer(rs.getInt("customer_id"), rs.getString("name"), rs.getDate("dob"),
						rs.getString("address"), rs.getString("phone"), rs.getString("email"),
						rs.getString("identity_number"), rs.getTimestamp("created_at") // ← THÊM
				);
			}
		}
		return null;
	}

	public List<Customer> getAllCustomers() throws SQLException {
		System.out.println("[DEBUG] getAllCustomers");
		List<Customer> customers = new ArrayList<>();
		String sql = "SELECT * FROM Customer";
		try (Connection conn = DBConnection.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				// ← CẬP NHẬT: Thêm rs.getTimestamp("created_at")
				Customer customer = new Customer(rs.getInt("customer_id"), rs.getString("name"), rs.getDate("dob"),
						rs.getString("address"), rs.getString("phone"), rs.getString("email"),
						rs.getString("identity_number"), rs.getTimestamp("created_at") // ← THÊM
				);
				customers.add(customer);
			}
		}
		return customers;
	}

	public void updateCustomer(Customer customer) throws SQLException {
		System.out.println("[DEBUG] updateCustomer: " + customer.getCustomerId());
		String sql = "UPDATE Customer SET name = ?, dob = ?, address = ?, phone = ?, email = ?, identity_number = ? WHERE customer_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, customer.getName());
			stmt.setDate(2, customer.getDob());
			stmt.setString(3, customer.getAddress());
			stmt.setString(4, customer.getPhone());
			stmt.setString(5, customer.getEmail());
			stmt.setString(6, customer.getIdentityNumber());
			stmt.setInt(7, customer.getCustomerId());
			stmt.executeUpdate();
		}
	}

	public void deleteCustomer(int id) throws SQLException {
		System.out.println("[DEBUG] deleteCustomer: " + id);
		String sql = "DELETE FROM Customer WHERE customer_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, id);
			stmt.executeUpdate();
		}
	}

	public boolean isCustomerPhoneExists(String phone) throws SQLException {
		System.out.println("[DEBUG] isCustomerPhoneExists: " + phone);
		String sql = "SELECT 1 FROM Customer WHERE phone = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, phone);
			ResultSet rs = ps.executeQuery();
			return rs.next();
		}
	}

	public boolean isCustomerEmailExists(String email) throws SQLException {
		System.out.println("[DEBUG] isCustomerEmailExists: " + email);
		String sql = "SELECT 1 FROM Customer WHERE email = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, email);
			ResultSet rs = ps.executeQuery();
			return rs.next();
		}
	}

	public boolean isIdentityNumberExists(String identity) throws SQLException {
		System.out.println("[DEBUG] isIdentityNumberExists: " + identity);
		String sql = "SELECT 1 FROM Customer WHERE identity_number = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, identity);
			ResultSet rs = ps.executeQuery();
			return rs.next();
		}
	}

	// ✅ THÊM vào CustomerDAO.java

	public void addCustomerWithConnection(Connection conn, Customer customer) throws SQLException {
		System.out.println("[DEBUG] addCustomerWithConnection: " + customer.getName());
		String sql = "INSERT INTO Customer(name, dob, address, phone, email, identity_number) VALUES (?, ?, ?, ?, ?, ?)";
		try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			stmt.setString(1, customer.getName());
			stmt.setDate(2, customer.getDob());
			stmt.setString(3, customer.getAddress());
			stmt.setString(4, customer.getPhone());
			stmt.setString(5, customer.getEmail());
			stmt.setString(6, customer.getIdentityNumber());
			stmt.executeUpdate();

			// ← LẤY auto-generated customerId
			ResultSet rs = stmt.getGeneratedKeys();
			if (rs.next()) {
				customer.setCustomerId(rs.getInt(1));
			}
		}
	}

	// ✅ THÊM: Check duplicate với Connection
	public boolean isCustomerPhoneExistsWithConnection(Connection conn, String phone) throws SQLException {
		System.out.println("[DEBUG] isCustomerPhoneExistsWithConnection: " + phone);
		String sql = "SELECT 1 FROM Customer WHERE phone = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, phone);
			ResultSet rs = ps.executeQuery();
			return rs.next();
		}
	}

	public boolean isCustomerEmailExistsWithConnection(Connection conn, String email) throws SQLException {
		System.out.println("[DEBUG] isCustomerEmailExistsWithConnection: " + email);
		String sql = "SELECT 1 FROM Customer WHERE email = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, email);
			ResultSet rs = ps.executeQuery();
			return rs.next();
		}
	}

	public boolean isIdentityNumberExistsWithConnection(Connection conn, String identity) throws SQLException {
		System.out.println("[DEBUG] isIdentityNumberExistsWithConnection: " + identity);
		String sql = "SELECT 1 FROM Customer WHERE identity_number = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, identity);
			ResultSet rs = ps.executeQuery();
			return rs.next();
		}
	}
}