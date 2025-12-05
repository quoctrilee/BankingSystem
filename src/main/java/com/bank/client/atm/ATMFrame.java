package com.bank.client.atm;

import com.bank.client.CardClient;
import com.bank.client.AccountClient;
import com.bank.client.AuthClient;
import com.bank.client.session.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

/**
 * ATMFrame - Giao diện ATM hoàn chỉnh Author: quoctrilee Date: 2025-11-23
 */
public class ATMFrame extends JFrame {
	private CardLayout cardLayout;
	private JPanel mainPanel;
	private JLabel balanceLabel;
	private JLabel cardNumberLabel;

	private String tempCardNumber;
	private String tempPin;

	// ✅ Clients
	private CardClient cardClient; // Xử lý logic thẻ
	private AccountClient accountClient; // Xử lý balance
	private AuthClient authClient; // Xử lý logout

	// ATM Color Scheme
	private final Color ATM_PRIMARY = new Color(0, 102, 204);
	private final Color ATM_SECONDARY = new Color(51, 153, 255);
	private final Color ATM_BACKGROUND = new Color(240, 240, 240);
	private final Color ATM_SCREEN = new Color(30, 30, 30);
	private final Color ATM_SCREEN_TEXT = new Color(0, 255, 0);
	private final Color ATM_BUTTON = new Color(70, 70, 70);
	private final Color ATM_BUTTON_PRESSED = new Color(100, 100, 100);

	public ATMFrame() {
		// Khởi tạo clients
		this.cardClient = new CardClient("localhost", 9999);
		this.accountClient = new AccountClient("localhost", 9999);
		this.authClient = new AuthClient("localhost", 9999);

		setTitle("ATM - Banking System");
		setSize(900, 650);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);

		cardLayout = new CardLayout();
		mainPanel = new JPanel(cardLayout);

		mainPanel.add(createWelcomePanel(), "WELCOME");
		mainPanel.add(createCardInputPanel(), "CARD_INPUT");
		mainPanel.add(createPinInputPanel(), "PIN_INPUT");
		mainPanel.add(createMainMenuPanel(), "MAIN_MENU");
		mainPanel.add(createWithdrawPanel(), "WITHDRAW");
		mainPanel.add(createDepositPanel(), "DEPOSIT");
		mainPanel.add(createBalancePanel(), "BALANCE");

		add(mainPanel);

		cardLayout.show(mainPanel, "WELCOME");
		setVisible(true);
	}

	// ==================== WELCOME PANEL ====================
	private JPanel createWelcomePanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(ATM_PRIMARY);

		JPanel centerPanel = new JPanel();
		centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
		centerPanel.setBackground(ATM_PRIMARY);
		centerPanel.setBorder(new EmptyBorder(100, 50, 100, 50));

		JLabel titleLabel = new JLabel("🏧 ATM SYSTEM");
		titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
		titleLabel.setForeground(Color.WHITE);
		titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel subtitleLabel = new JLabel("Banking Services 24/7");
		subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
		subtitleLabel.setForeground(new Color(220, 220, 220));
		subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JButton startButton = createATMButton("Chèn thẻ để bắt đầu", 300, 60);
		startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		startButton.addActionListener(e -> cardLayout.show(mainPanel, "CARD_INPUT"));

		centerPanel.add(titleLabel);
		centerPanel.add(Box.createVerticalStrut(20));
		centerPanel.add(subtitleLabel);
		centerPanel.add(Box.createVerticalStrut(80));
		centerPanel.add(startButton);

		panel.add(centerPanel, BorderLayout.CENTER);

		return panel;
	}

	// ==================== CARD INPUT PANEL ====================
	private JPanel createCardInputPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(ATM_BACKGROUND);

		JPanel screenPanel = new JPanel();
		screenPanel.setLayout(new BoxLayout(screenPanel, BoxLayout.Y_AXIS));
		screenPanel.setBackground(ATM_SCREEN);
		screenPanel.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(40, 40, 20, 40),
				BorderFactory.createLineBorder(ATM_SCREEN_TEXT, 2)));

		JLabel instructionLabel = new JLabel("NHẬP SỐ THẺ ATM");
		instructionLabel.setFont(new Font("Courier New", Font.BOLD, 24));
		instructionLabel.setForeground(ATM_SCREEN_TEXT);
		instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JTextField cardField = new JTextField(20);
		cardField.setFont(new Font("Courier New", Font.BOLD, 20));
		cardField.setHorizontalAlignment(JTextField.CENTER);
		cardField.setMaximumSize(new Dimension(400, 50));
		cardField.setBackground(new Color(50, 50, 50));
		cardField.setForeground(ATM_SCREEN_TEXT);
		cardField.setCaretColor(ATM_SCREEN_TEXT);
		cardField.setBorder(BorderFactory.createLineBorder(ATM_SCREEN_TEXT, 2));

		JLabel hintLabel = new JLabel("(14 chữ số)");
		hintLabel.setFont(new Font("Courier New", Font.PLAIN, 14));
		hintLabel.setForeground(new Color(150, 150, 150));
		hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		screenPanel.add(Box.createVerticalStrut(80));
		screenPanel.add(instructionLabel);
		screenPanel.add(Box.createVerticalStrut(30));
		screenPanel.add(cardField);
		screenPanel.add(Box.createVerticalStrut(10));
		screenPanel.add(hintLabel);
		screenPanel.add(Box.createVerticalGlue());

		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
		buttonPanel.setBackground(ATM_BACKGROUND);

		JButton confirmButton = createATMButton("XÁC NHẬN", 150, 50);
		JButton cancelButton = createATMButton("HUỶ", 150, 50);
		cancelButton.setBackground(new Color(180, 50, 50));

		confirmButton.addActionListener(e -> {
			String cardNumber = cardField.getText().trim();
			if (cardNumber.matches("\\d{14}")) {
				tempCardNumber = cardNumber;
				cardLayout.show(mainPanel, "PIN_INPUT");
			} else {
				JOptionPane.showMessageDialog(this, "Số thẻ không hợp lệ!\nVui lòng nhập đúng 14 chữ số.", "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			}
		});

		cancelButton.addActionListener(e -> {
			cardField.setText("");
			cardLayout.show(mainPanel, "WELCOME");
		});

		buttonPanel.add(confirmButton);
		buttonPanel.add(cancelButton);

		panel.add(screenPanel, BorderLayout.CENTER);
		panel.add(buttonPanel, BorderLayout.SOUTH);

		return panel;
	}

	// ==================== PIN INPUT PANEL ====================
	private JPanel createPinInputPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(ATM_BACKGROUND);

		JPanel screenPanel = new JPanel();
		screenPanel.setLayout(new BoxLayout(screenPanel, BoxLayout.Y_AXIS));
		screenPanel.setBackground(ATM_SCREEN);
		screenPanel.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(40, 40, 20, 40),
				BorderFactory.createLineBorder(ATM_SCREEN_TEXT, 2)));

		JLabel instructionLabel = new JLabel("NHẬP MÃ PIN");
		instructionLabel.setFont(new Font("Courier New", Font.BOLD, 24));
		instructionLabel.setForeground(ATM_SCREEN_TEXT);
		instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JPasswordField pinField = new JPasswordField(10);
		pinField.setFont(new Font("Courier New", Font.BOLD, 24));
		pinField.setHorizontalAlignment(JTextField.CENTER);
		pinField.setMaximumSize(new Dimension(300, 50));
		pinField.setBackground(new Color(50, 50, 50));
		pinField.setForeground(ATM_SCREEN_TEXT);
		pinField.setCaretColor(ATM_SCREEN_TEXT);
		pinField.setBorder(BorderFactory.createLineBorder(ATM_SCREEN_TEXT, 2));
		pinField.setEchoChar('●');

		JLabel hintLabel = new JLabel("(Tối thiểu 6 chữ số)");
		hintLabel.setFont(new Font("Courier New", Font.PLAIN, 14));
		hintLabel.setForeground(new Color(150, 150, 150));
		hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		screenPanel.add(Box.createVerticalStrut(80));
		screenPanel.add(instructionLabel);
		screenPanel.add(Box.createVerticalStrut(30));
		screenPanel.add(pinField);
		screenPanel.add(Box.createVerticalStrut(10));
		screenPanel.add(hintLabel);
		screenPanel.add(Box.createVerticalGlue());

		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
		buttonPanel.setBackground(ATM_BACKGROUND);

		JButton confirmButton = createATMButton("XÁC NHẬN", 150, 50);
		JButton cancelButton = createATMButton("HUỶ", 150, 50);
		cancelButton.setBackground(new Color(180, 50, 50));

		confirmButton.addActionListener(e -> handlePinVerification(new String(pinField.getPassword())));
		cancelButton.addActionListener(e -> {
			pinField.setText("");
			tempCardNumber = null;
			cardLayout.show(mainPanel, "WELCOME");
		});

		pinField.addActionListener(e -> handlePinVerification(new String(pinField.getPassword())));

		buttonPanel.add(confirmButton);
		buttonPanel.add(cancelButton);

		panel.add(screenPanel, BorderLayout.CENTER);
		panel.add(buttonPanel, BorderLayout.SOUTH);

		return panel;
	}

	// ✅ PIN VERIFICATION - Dùng CardClient
	private void handlePinVerification(String pin) {
		if (pin.length() < 6) {
			JOptionPane.showMessageDialog(this, "PIN phải có ít nhất 6 chữ số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			return;
		}

		tempPin = pin;

		// BƯỚC 1: Verify card + PIN
		String[] verifyResult = cardClient.verifyCardAndPin(tempCardNumber, pin);

		if (!"SUCCESS".equals(verifyResult[0])) {
			String errorMsg = verifyResult.length > 1 ? verifyResult[1] : "Xác thực thất bại";
			JOptionPane.showMessageDialog(this, errorMsg, "Lỗi", JOptionPane.ERROR_MESSAGE);
			return;
		}

		try {
			// Parse: SUCCESS|cardId|accountId|accountNumber
			int cardId = Integer.parseInt(verifyResult[1]);
			int accountId = Integer.parseInt(verifyResult[2]);
			String accountNumber = verifyResult[3];

			// BƯỚC 2: Tạo ATM session
			String deviceInfo = "ATM Terminal " + System.currentTimeMillis();
			String ipAddress = "127.0.0.1";

			String[] sessionResult = cardClient.createATMSession(cardId, accountId, tempCardNumber, deviceInfo,
					ipAddress);

			if ("SUCCESS".equals(sessionResult[0]) && sessionResult.length >= 2) {
				String sessionId = sessionResult[1];

				// BƯỚC 3: Lưu session
				SessionManager.getInstance().setATMSession(sessionId, tempCardNumber, accountId, cardId, accountNumber);

				// BƯỚC 4: Update UI
				updateCardNumberLabel();
				refreshBalance();
				cardLayout.show(mainPanel, "MAIN_MENU");
			} else {
				String errorMsg = sessionResult.length > 1 ? sessionResult[1] : "Unknown error";
				JOptionPane.showMessageDialog(this, "Không thể tạo phiên làm việc!\n" + errorMsg, "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			}

		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi xử lý dữ liệu: " + e.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void updateCardNumberLabel() {
		if (tempCardNumber != null && tempCardNumber.length() >= 8) {
			String masked = tempCardNumber.substring(0, 4) + " **** **** "
					+ tempCardNumber.substring(tempCardNumber.length() - 4);
			cardNumberLabel.setText("Thẻ: " + masked);
		}
	}

	// ==================== MAIN MENU PANEL ====================
	private JPanel createMainMenuPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(ATM_BACKGROUND);

		JPanel screenPanel = new JPanel();
		screenPanel.setLayout(new BoxLayout(screenPanel, BoxLayout.Y_AXIS));
		screenPanel.setBackground(ATM_SCREEN);
		screenPanel.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(30, 30, 20, 30),
				BorderFactory.createLineBorder(ATM_SCREEN_TEXT, 2)));

		JLabel titleLabel = new JLabel("MENU CHÍNH");
		titleLabel.setFont(new Font("Courier New", Font.BOLD, 28));
		titleLabel.setForeground(ATM_SCREEN_TEXT);
		titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		cardNumberLabel = new JLabel("Thẻ: ••••");
		cardNumberLabel.setFont(new Font("Courier New", Font.PLAIN, 16));
		cardNumberLabel.setForeground(new Color(150, 150, 150));
		cardNumberLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JPanel menuPanel = new JPanel(new GridLayout(2, 2, 20, 20));
		menuPanel.setBackground(ATM_SCREEN);
		menuPanel.setMaximumSize(new Dimension(600, 300));

		JButton withdrawBtn = createMenuButton("RÚT TIỀN");
		JButton depositBtn = createMenuButton("NẠP TIỀN");
		JButton balanceBtn = createMenuButton("XEM SỐ DƯ");
		JButton exitBtn = createMenuButton("THOÁT");
		exitBtn.setBackground(new Color(180, 50, 50));

		withdrawBtn.addActionListener(e -> cardLayout.show(mainPanel, "WITHDRAW"));
		depositBtn.addActionListener(e -> cardLayout.show(mainPanel, "DEPOSIT"));
		balanceBtn.addActionListener(e -> {
			refreshBalance();
			cardLayout.show(mainPanel, "BALANCE");
		});
		exitBtn.addActionListener(e -> handleLogout());

		menuPanel.add(withdrawBtn);
		menuPanel.add(depositBtn);
		menuPanel.add(balanceBtn);
		menuPanel.add(exitBtn);

		screenPanel.add(Box.createVerticalStrut(40));
		screenPanel.add(titleLabel);
		screenPanel.add(Box.createVerticalStrut(10));
		screenPanel.add(cardNumberLabel);
		screenPanel.add(Box.createVerticalStrut(40));
		screenPanel.add(menuPanel);
		screenPanel.add(Box.createVerticalGlue());

		panel.add(screenPanel, BorderLayout.CENTER);

		return panel;
	}

	// ==================== WITHDRAW PANEL ====================
	private JPanel createWithdrawPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(ATM_BACKGROUND);

		JPanel screenPanel = new JPanel();
		screenPanel.setLayout(new BoxLayout(screenPanel, BoxLayout.Y_AXIS));
		screenPanel.setBackground(ATM_SCREEN);
		screenPanel.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(30, 30, 20, 30),
				BorderFactory.createLineBorder(ATM_SCREEN_TEXT, 2)));

		JLabel titleLabel = new JLabel("RÚT TIỀN");
		titleLabel.setFont(new Font("Courier New", Font.BOLD, 28));
		titleLabel.setForeground(ATM_SCREEN_TEXT);
		titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel balanceDisplayLabel = new JLabel("Số dư: Đang tải...");
		balanceDisplayLabel.setFont(new Font("Courier New", Font.BOLD, 18));
		balanceDisplayLabel.setForeground(new Color(0, 200, 0));
		balanceDisplayLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JPanel amountPanel = new JPanel(new GridLayout(2, 3, 15, 15));
		amountPanel.setBackground(ATM_SCREEN);
		amountPanel.setMaximumSize(new Dimension(600, 200));

		String[] amounts = { "100,000", "200,000", "500,000", "1,000,000", "2,000,000", "Số khác" };

		for (String amount : amounts) {
			JButton btn = createMenuButton(amount + " đ");
			btn.addActionListener(e -> {
				if (amount.equals("Số khác")) {
					String customAmount = JOptionPane.showInputDialog(this, "Nhập số tiền muốn rút:");
					if (customAmount != null && !customAmount.isEmpty()) {
						processWithdraw(customAmount);
					}
				} else {
					processWithdraw(amount.replace(",", ""));
				}
			});
			amountPanel.add(btn);
		}

		JButton backBtn = createATMButton("← QUAY LẠI", 200, 50);
		backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MAIN_MENU"));
		backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

		screenPanel.add(Box.createVerticalStrut(30));
		screenPanel.add(titleLabel);
		screenPanel.add(Box.createVerticalStrut(20));
		screenPanel.add(balanceDisplayLabel);
		screenPanel.add(Box.createVerticalStrut(30));
		screenPanel.add(amountPanel);
		screenPanel.add(Box.createVerticalStrut(20));
		screenPanel.add(backBtn);
		screenPanel.add(Box.createVerticalGlue());

		panel.add(screenPanel, BorderLayout.CENTER);

		return panel;
	}

	// ✅ WITHDRAW - Dùng CardClient
	private void processWithdraw(String amountStr) {
		String sessionId = SessionManager.getInstance().getSessionId();
		String cardNumber = SessionManager.getInstance().getCardNumber();
		int userId = SessionManager.getInstance().getUserId(); // -1 cho ATM

		String result = cardClient.withdrawByCard(sessionId, cardNumber, tempPin, amountStr, userId, "Rút tiền ATM");

		if (result.contains("Session invalid or expired")) {
			JOptionPane.showMessageDialog(this, "Phiên giao dịch hết hạn!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			handleLogout();
			return;
		}

		JOptionPane.showMessageDialog(this, result, "Kết quả",
				result.contains("thành công") ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

		if (result.contains("thành công")) {
			refreshBalance();
			cardLayout.show(mainPanel, "MAIN_MENU");
		}
	}

	// ==================== DEPOSIT PANEL ====================
	private JPanel createDepositPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(ATM_BACKGROUND);

		JPanel screenPanel = new JPanel();
		screenPanel.setLayout(new BoxLayout(screenPanel, BoxLayout.Y_AXIS));
		screenPanel.setBackground(ATM_SCREEN);
		screenPanel.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(40, 40, 20, 40),
				BorderFactory.createLineBorder(ATM_SCREEN_TEXT, 2)));

		JLabel titleLabel = new JLabel("NẠP TIỀN");
		titleLabel.setFont(new Font("Courier New", Font.BOLD, 28));
		titleLabel.setForeground(ATM_SCREEN_TEXT);
		titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel instructionLabel = new JLabel("Nhập số tiền muốn nạp:");
		instructionLabel.setFont(new Font("Courier New", Font.PLAIN, 18));
		instructionLabel.setForeground(ATM_SCREEN_TEXT);
		instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JTextField amountField = new JTextField(15);
		amountField.setFont(new Font("Courier New", Font.BOLD, 22));
		amountField.setHorizontalAlignment(JTextField.CENTER);
		amountField.setMaximumSize(new Dimension(400, 50));
		amountField.setBackground(new Color(50, 50, 50));
		amountField.setForeground(ATM_SCREEN_TEXT);
		amountField.setCaretColor(ATM_SCREEN_TEXT);
		amountField.setBorder(BorderFactory.createLineBorder(ATM_SCREEN_TEXT, 2));

		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
		buttonPanel.setBackground(ATM_SCREEN);

		JButton confirmBtn = createATMButton("XÁC NHẬN", 150, 50);
		JButton backBtn = createATMButton("QUAY LẠI", 150, 50);

		confirmBtn.addActionListener(e -> {
			String amount = amountField.getText().trim();
			if (!amount.isEmpty() && amount.matches("\\d+")) {
				processDeposit(amount);
				amountField.setText("");
			} else {
				JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		backBtn.addActionListener(e -> {
			amountField.setText("");
			cardLayout.show(mainPanel, "MAIN_MENU");
		});

		buttonPanel.add(confirmBtn);
		buttonPanel.add(backBtn);

		screenPanel.add(Box.createVerticalStrut(80));
		screenPanel.add(titleLabel);
		screenPanel.add(Box.createVerticalStrut(40));
		screenPanel.add(instructionLabel);
		screenPanel.add(Box.createVerticalStrut(20));
		screenPanel.add(amountField);
		screenPanel.add(Box.createVerticalStrut(40));
		screenPanel.add(buttonPanel);
		screenPanel.add(Box.createVerticalGlue());

		panel.add(screenPanel, BorderLayout.CENTER);

		return panel;
	}

	// ✅ DEPOSIT - Dùng CardClient
	private void processDeposit(String amountStr) {
		String sessionId = SessionManager.getInstance().getSessionId();
		String cardNumber = SessionManager.getInstance().getCardNumber();
		int userId = SessionManager.getInstance().getUserId(); // -1 cho ATM

		String result = cardClient.depositByCard(sessionId, cardNumber, tempPin, amountStr, userId, "Nạp tiền ATM");

		if (result.contains("Session invalid or expired")) {
			JOptionPane.showMessageDialog(this, "Phiên giao dịch hết hạn!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			handleLogout();
			return;
		}

		JOptionPane.showMessageDialog(this, result, "Kết quả",
				result.contains("thành công") ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

		if (result.contains("thành công")) {
			refreshBalance();
			cardLayout.show(mainPanel, "MAIN_MENU");
		}
	}

	// ==================== BALANCE PANEL ====================
	private JPanel createBalancePanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(ATM_BACKGROUND);

		JPanel screenPanel = new JPanel();
		screenPanel.setLayout(new BoxLayout(screenPanel, BoxLayout.Y_AXIS));
		screenPanel.setBackground(ATM_SCREEN);
		screenPanel.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(50, 50, 30, 50),
				BorderFactory.createLineBorder(ATM_SCREEN_TEXT, 2)));

		JLabel titleLabel = new JLabel("SỐ DƯ TÀI KHOẢN");
		titleLabel.setFont(new Font("Courier New", Font.BOLD, 26));
		titleLabel.setForeground(ATM_SCREEN_TEXT);
		titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		balanceLabel = new JLabel("Đang tải...");
		balanceLabel.setFont(new Font("Courier New", Font.BOLD, 42));
		balanceLabel.setForeground(new Color(0, 255, 0));
		balanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel currencyLabel = new JLabel("VNĐ");
		currencyLabel.setFont(new Font("Courier New", Font.PLAIN, 20));
		currencyLabel.setForeground(new Color(150, 150, 150));
		currencyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		JButton backBtn = createATMButton("← QUAY LẠI MENU", 250, 50);
		backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MAIN_MENU"));
		backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

		screenPanel.add(Box.createVerticalStrut(80));
		screenPanel.add(titleLabel);
		screenPanel.add(Box.createVerticalStrut(50));
		screenPanel.add(balanceLabel);
		screenPanel.add(Box.createVerticalStrut(10));
		screenPanel.add(currencyLabel);
		screenPanel.add(Box.createVerticalStrut(80));
		screenPanel.add(backBtn);
		screenPanel.add(Box.createVerticalGlue());

		panel.add(screenPanel, BorderLayout.CENTER);

		return panel;
	}

	// ==================== HELPER METHODS ====================

	private JButton createATMButton(String text, int width, int height) {
		JButton button = new JButton(text);
		button.setFont(new Font("Segoe UI", Font.BOLD, 14));
		button.setForeground(Color.WHITE);
		button.setBackground(ATM_BUTTON);
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setPreferredSize(new Dimension(width, height));
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));

		button.addMouseListener(new MouseAdapter() {
			public void mouseEntered(MouseEvent e) {
				button.setBackground(ATM_BUTTON_PRESSED);
			}

			public void mouseExited(MouseEvent e) {
				button.setBackground(ATM_BUTTON);
			}
		});

		return button;
	}

	private JButton createMenuButton(String text) {
		JButton button = new JButton(text);
		button.setFont(new Font("Segoe UI", Font.BOLD, 16));
		button.setForeground(Color.WHITE);
		button.setBackground(new Color(0, 120, 180));
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));

		button.addMouseListener(new MouseAdapter() {
			public void mouseEntered(MouseEvent e) {
				button.setBackground(new Color(0, 150, 220));
			}

			public void mouseExited(MouseEvent e) {
				button.setBackground(new Color(0, 120, 180));
			}
		});

		return button;
	}

	// ✅ REFRESH BALANCE - Dùng AccountClient
	private void refreshBalance() {
		new SwingWorker<String, Void>() {
			@Override
			protected String doInBackground() {
				String sessionId = SessionManager.getInstance().getSessionId();
				String accountNumber = SessionManager.getInstance().getAccountNumber();
				return accountClient.getBalance(sessionId, accountNumber);
			}

			@Override
			protected void done() {
				try {
					String balance = get();
					if (balance != null && balance.contains("Session invalid or expired")) {
						balanceLabel.setText("Hết hạn");
						return;
					}
					if (balance != null && !balance.startsWith("ERROR")) {
						balanceLabel.setText(formatMoney(balance));
					} else {
						balanceLabel.setText("Lỗi");
					}
				} catch (Exception e) {
					balanceLabel.setText("Lỗi");
					e.printStackTrace();
				}
			}
		}.execute();
	}

	private String formatMoney(String amount) {
		try {
			double value = Double.parseDouble(amount.replaceAll("[^0-9.]", ""));
			DecimalFormat formatter = new DecimalFormat("#,###");
			return formatter.format(value);
		} catch (Exception e) {
			return amount;
		}
	}

	// ✅ LOGOUT - Dùng AuthClient
	private void handleLogout() {
		String sessionId = SessionManager.getInstance().getSessionId();
		if (sessionId != null && !sessionId.isEmpty()) {
			authClient.logout(sessionId);
		}
		SessionManager.getInstance().clearSession();
		tempCardNumber = null;
		tempPin = null;
		if (cardNumberLabel != null) {
			cardNumberLabel.setText("Thẻ: ••••");
		}
		cardLayout.show(mainPanel, "WELCOME");
		JOptionPane.showMessageDialog(this, "Cảm ơn bạn đã sử dụng dịch vụ ATM!", "Tạm biệt",
				JOptionPane.INFORMATION_MESSAGE);
	}
}