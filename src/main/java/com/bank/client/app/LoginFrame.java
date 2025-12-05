package com.bank.client.app;

import com.bank.client.AuthClient;
import com.bank.client.session.SessionManager; // ← Import từ package session
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
	private JTextField phoneField = new JTextField(20);
	private JPasswordField passwordField = new JPasswordField(20);
	private AuthClient authClient = new AuthClient("localhost", 9999);

	public LoginFrame() {
		setTitle("Đăng nhập - Hệ thống Ngân hàng");
		setSize(480, 380);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setResizable(false);

		JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
		mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
		mainPanel.setBackground(Color.WHITE);

		JLabel titleLabel = new JLabel("ĐĂNG NHẬP", SwingConstants.CENTER);
		titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
		titleLabel.setForeground(new Color(41, 128, 185));
		mainPanel.add(titleLabel, BorderLayout.NORTH);

		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setBackground(Color.WHITE);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(8, 5, 8, 5);

		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0.3;
		JLabel phoneLabel = new JLabel("Số điện thoại:");
		phoneLabel.setFont(new Font("Arial", Font.PLAIN, 13));
		formPanel.add(phoneLabel, gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.7;
		phoneField.setFont(new Font("Arial", Font.PLAIN, 13));
		phoneField.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
		formPanel.add(phoneField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0.3;
		JLabel passLabel = new JLabel("Mật khẩu:");
		passLabel.setFont(new Font("Arial", Font.PLAIN, 13));
		formPanel.add(passLabel, gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.7;
		passwordField.setFont(new Font("Arial", Font.PLAIN, 13));
		passwordField.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
		formPanel.add(passwordField, gbc);

		mainPanel.add(formPanel, BorderLayout.CENTER);

		JPanel btnPanel = new JPanel(new GridLayout(3, 1, 0, 10));
		btnPanel.setBackground(Color.WHITE);
		btnPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

		JButton loginBtn = createStyledButton("Đăng nhập", new Color(41, 128, 185), Color.WHITE);
		JButton changePassBtn = createStyledButton("Đổi mật khẩu", new Color(230, 230, 230), new Color(60, 60, 60));
		JButton registerBtn = createStyledButton("Đăng ký tài khoản mới", new Color(46, 204, 113), Color.WHITE);

		btnPanel.add(loginBtn);
		btnPanel.add(changePassBtn);
		btnPanel.add(registerBtn);

		mainPanel.add(btnPanel, BorderLayout.SOUTH);

		add(mainPanel);

		loginBtn.addActionListener(e -> doLogin());
		changePassBtn.addActionListener(e -> openChangePassword());
		registerBtn.addActionListener(e -> openRegister());

		passwordField.addActionListener(e -> doLogin());

		setLocationRelativeTo(null);
		setVisible(true);
	}

	private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
		JButton btn = new JButton(text);
		btn.setFont(new Font("Arial", Font.BOLD, 13));
		btn.setBackground(bgColor);
		btn.setForeground(fgColor);
		btn.setFocusPainted(false);
		btn.setBorderPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setPreferredSize(new Dimension(0, 35));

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

	private void doLogin() {
		String phone = phoneField.getText().trim();
		String password = new String(passwordField.getPassword());

		if (phone.isEmpty() || password.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ thông tin!");
			return;
		}

		String[] result = authClient.loginWithInfo(phone, password);
		System.out.println("[DEBUG] login result length: " + result.length);
		for (int i = 0; i < result.length; i++) {
			System.out.println("[DEBUG] result[" + i + "]: " + result[i]);
		}

		if ("LOGIN_SUCCESS".equals(result[0]) && result.length >= 7) {
			try {
				int userId = Integer.parseInt(result[1]);
				int accountId = Integer.parseInt(result[2]);
				int cardId = Integer.parseInt(result[3]);
				String customerName = result[4];
				String accountNumber = result[5];
				String sessionId = result[6];

				// ← SỬA: setSession() → setAppSession()
				SessionManager.getInstance().setAppSession(sessionId, userId, accountId, cardId, customerName,
						accountNumber);

				new MainFrame();
				dispose();
			} catch (Exception ex) {
				ex.printStackTrace();
				JOptionPane.showMessageDialog(this, "Lỗi dữ liệu trả về từ server!\n" + ex.getMessage());
			}
		} else {
			String msg = (result.length > 1) ? result[1] : "Đăng nhập thất bại";
			JOptionPane.showMessageDialog(this, msg);
		}
	}

	private void openChangePassword() {
		new ChangePasswordFrame();
	}

	private void openRegister() {
		this.setVisible(false);
		new RegisterFrame(this);
	}
}