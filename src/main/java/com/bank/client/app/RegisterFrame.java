package com.bank.client.app;

import com.bank.client.AuthClient;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterFrame extends JFrame {
	private CardLayout cardLayout = new CardLayout();
	private JPanel cardPanel = new JPanel(cardLayout);

	// Trang 1: Thông tin cá nhân
	private JTextField nameField = new JTextField(20);
	private JTextField dobField = new JTextField(20);
	private JTextField addressField = new JTextField(20);
	private JTextField phoneField = new JTextField(20);
	private JTextField emailField = new JTextField(20);
	private JTextField identityField = new JTextField(20);

	// Trang 2: Thông tin đăng nhập và tài khoản
	private JTextField accountNumberField = new JTextField(20);
	private JPasswordField passwordField = new JPasswordField(20);
	private JPasswordField confirmPasswordField = new JPasswordField(20);

	private final JFrame loginFrame; // giữ lại tham chiếu

	public RegisterFrame(JFrame loginFrame) {
		this.loginFrame = loginFrame;
		setTitle("Đăng ký tài khoản ngân hàng");
		setSize(550, 520);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);

		// ===== TRANG 1 =====
		JPanel page1 = new JPanel(new BorderLayout(15, 15));
		page1.setBackground(Color.WHITE);
		page1.setBorder(new EmptyBorder(30, 40, 30, 40));

		// Title trang 1
		JLabel title1 = new JLabel("ĐĂNG KÝ TÀI KHOẢN - Bước 1/2", SwingConstants.CENTER);
		title1.setFont(new Font("Arial", Font.BOLD, 18));
		title1.setForeground(new Color(41, 128, 185));
		page1.add(title1, BorderLayout.NORTH);

		// Form panel trang 1
		JPanel form1 = new JPanel(new GridBagLayout());
		form1.setBackground(Color.WHITE);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(8, 5, 8, 5);

		addFormField(form1, gbc, 0, "Họ tên:", nameField);
		addFormField(form1, gbc, 1, "Ngày sinh (yyyy-mm-dd):", dobField);
		addFormField(form1, gbc, 2, "Địa chỉ:", addressField);
		addFormField(form1, gbc, 3, "Số điện thoại:", phoneField);
		addFormField(form1, gbc, 4, "Email:", emailField);
		addFormField(form1, gbc, 5, "Số định danh:", identityField);

		page1.add(form1, BorderLayout.CENTER);

		// Button panel trang 1
		JPanel btnPanel1 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		btnPanel1.setBackground(Color.WHITE);
		JButton nextBtn = createStyledButton("Tiếp theo >>", new Color(41, 128, 185), Color.WHITE);
		btnPanel1.add(nextBtn);
		page1.add(btnPanel1, BorderLayout.SOUTH);

		// ===== TRANG 2 =====
		JPanel page2 = new JPanel(new BorderLayout(15, 15));
		page2.setBackground(Color.WHITE);
		page2.setBorder(new EmptyBorder(30, 40, 30, 40));

		// Title trang 2
		JLabel title2 = new JLabel("ĐĂNG KÝ TÀI KHOẢN - Bước 2/2", SwingConstants.CENTER);
		title2.setFont(new Font("Arial", Font.BOLD, 18));
		title2.setForeground(new Color(41, 128, 185));
		page2.add(title2, BorderLayout.NORTH);

		// Form panel trang 2
		JPanel form2 = new JPanel(new GridBagLayout());
		form2.setBackground(Color.WHITE);
		GridBagConstraints gbc2 = new GridBagConstraints();
		gbc2.fill = GridBagConstraints.HORIZONTAL;
		gbc2.insets = new Insets(8, 5, 8, 5);

		addFormField(form2, gbc2, 0, "Số tài khoản:", accountNumberField);
		addFormField(form2, gbc2, 1, "Mật khẩu:", passwordField);
		addFormField(form2, gbc2, 2, "Nhập lại mật khẩu:", confirmPasswordField);

		page2.add(form2, BorderLayout.CENTER);

		// Button panel trang 2
		JPanel btnPanel2 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		btnPanel2.setBackground(Color.WHITE);
		JButton backBtn = createStyledButton("<< Quay lại", new Color(230, 230, 230), new Color(60, 60, 60));
		JButton submitBtn = createStyledButton("Hoàn tất đăng ký", new Color(46, 204, 113), Color.WHITE);
		btnPanel2.add(backBtn);
		btnPanel2.add(submitBtn);
		page2.add(btnPanel2, BorderLayout.SOUTH);

		cardPanel.add(page1, "PAGE1");
		cardPanel.add(page2, "PAGE2");
		add(cardPanel);

		nextBtn.addActionListener(e -> cardLayout.next(cardPanel));
		backBtn.addActionListener(e -> cardLayout.previous(cardPanel));
		submitBtn.addActionListener(e -> handleSubmit());

		setLocationRelativeTo(null);
		setVisible(true);
	}

	private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.weightx = 0.3;
		JLabel label = new JLabel(labelText);
		label.setFont(new Font("Arial", Font.PLAIN, 13));
		panel.add(label, gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.7;
		field.setFont(new Font("Arial", Font.PLAIN, 13));
		field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)),
				BorderFactory.createEmptyBorder(5, 8, 5, 8)));
		panel.add(field, gbc);
	}

	private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
		JButton btn = new JButton(text);
		btn.setFont(new Font("Arial", Font.BOLD, 13));
		btn.setBackground(bgColor);
		btn.setForeground(fgColor);
		btn.setFocusPainted(false);
		btn.setBorderPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setPreferredSize(new Dimension(150, 35));

		// Hover effect
		btn.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseEntered(java.awt.event.MouseEvent evt) {
				btn.setBackground(bgColor.darker());
			}

			public void mouseExited(java.awt.event.MouseEvent evt) {
				btn.setBackground(bgColor);
			}
		});

		return btn;
	}

	private void handleSubmit() {
		// Lấy dữ liệu và validate
		String name = nameField.getText().trim();
		String dob = dobField.getText().trim();
		String address = addressField.getText().trim();
		String phone = phoneField.getText().trim();
		String email = emailField.getText().trim();
		String identity = identityField.getText().trim();
		String accountNumber = accountNumberField.getText().trim();
		String password = new String(passwordField.getPassword());
		String confirmPassword = new String(confirmPasswordField.getPassword());

		if (name.isEmpty() || dob.isEmpty() || address.isEmpty() || phone.isEmpty() || email.isEmpty()
				|| identity.isEmpty() || accountNumber.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin!");
			return;
		}
		if (!password.equals(confirmPassword)) {
			JOptionPane.showMessageDialog(this, "Mật khẩu nhập lại không khớp!");
			return;
		}

		try {
			java.sql.Date.valueOf(dob);
		} catch (IllegalArgumentException e) {
			JOptionPane.showMessageDialog(this, "Ngày sinh phải nhập đúng định dạng yyyy-MM-dd!");
			return;
		}

		// Gửi dữ liệu tới server
		AuthClient authClient = new AuthClient("localhost", 9999);
		String result = authClient.register(name, dob, address, phone, email, identity, accountNumber, password);
		JOptionPane.showMessageDialog(this, result);
		if (result.toLowerCase().contains("success")) {
			dispose();
			if (loginFrame != null) {
				loginFrame.setVisible(true);
			}
		}
	}
}