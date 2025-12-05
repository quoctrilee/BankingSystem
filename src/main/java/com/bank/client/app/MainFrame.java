package com.bank.client.app;

import com.bank.client.AccountClient;
import com.bank.client.TransactionClient;
import com.bank.client.CardClient;
import com.bank.client.AuthClient;
import com.bank.client.session.SessionManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.DecimalFormat;

public class MainFrame extends JFrame {
	private JLabel balanceLabel;
	// ← XÓA: Không cần lưu trực tiếp nữa, dùng SessionManager
	private final AccountClient accountClient;
	private final TransactionClient transactionClient;
	private final CardClient cardClient;
	private final AuthClient authClient; // ← THÊM
	private JPanel mainPanel, cardPanel, userPanel;
	private CardLayout cardLayout;
	private JPanel centerPanel;

	// Modern color scheme
	private final Color PRIMARY_COLOR = new Color(99, 102, 241);
	private final Color SECONDARY_COLOR = new Color(139, 92, 246);
	private final Color BACKGROUND_COLOR = new Color(249, 250, 251);
	private final Color CARD_BACKGROUND = Color.WHITE;
	private final Color TEXT_PRIMARY = new Color(17, 24, 39);
	private final Color TEXT_SECONDARY = new Color(107, 114, 128);
	private final Color SUCCESS_COLOR = new Color(34, 197, 94);
	private final Color DANGER_COLOR = new Color(239, 68, 68);
	private final Color WARNING_COLOR = new Color(249, 115, 22);

	// ← CẬP NHẬT: Constructor không cần tham số, dùng SessionManager
	public MainFrame() {
		this.accountClient = new AccountClient("localhost", 9999);
		this.transactionClient = new TransactionClient("localhost", 9999);
		this.cardClient = new CardClient("localhost", 9999);
		this.authClient = new AuthClient("localhost", 9999); // ← THÊM

		setTitle("Banking App");
		setSize(420, 780);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);
		setLayout(new BorderLayout());
		getContentPane().setBackground(BACKGROUND_COLOR);

		cardLayout = new CardLayout();
		centerPanel = new JPanel(cardLayout);
		centerPanel.setBackground(BACKGROUND_COLOR);

		mainPanel = createMainPanel();
		cardPanel = createCardPanel();
		userPanel = createUserPanel();

		centerPanel.add(mainPanel, "MAIN");
		centerPanel.add(cardPanel, "CARD");
		centerPanel.add(userPanel, "USER");

		add(centerPanel, BorderLayout.CENTER);
		add(createBottomNav(), BorderLayout.SOUTH);

		cardLayout.show(centerPanel, "MAIN");
		setVisible(true);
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

	private JPanel createMainPanel() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(BACKGROUND_COLOR);
		panel.setBorder(new EmptyBorder(20, 20, 20, 20));

		RoundedGradientPanel headerPanel = new RoundedGradientPanel(20, PRIMARY_COLOR, SECONDARY_COLOR);
		headerPanel.setLayout(null);
		headerPanel.setPreferredSize(new Dimension(380, 200));
		headerPanel.setMinimumSize(new Dimension(380, 200));
		headerPanel.setMaximumSize(new Dimension(380, 200));

		JLabel greetingLabel = new JLabel("Xin chào,");
		greetingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		greetingLabel.setForeground(new Color(255, 255, 255, 200));
		greetingLabel.setBounds(25, 25, 330, 20);

		// ← CẬP NHẬT: Dùng SessionManager
		JLabel nameLabel = new JLabel(SessionManager.getInstance().getCustomerName());
		nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
		nameLabel.setForeground(Color.WHITE);
		nameLabel.setBounds(25, 45, 330, 30);

		JLabel balanceTitle = new JLabel("Số dư khả dụng");
		balanceTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		balanceTitle.setForeground(new Color(255, 255, 255, 180));
		balanceTitle.setBounds(25, 105, 330, 20);

		balanceLabel = new JLabel("...");
		balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
		balanceLabel.setForeground(Color.WHITE);
		balanceLabel.setBounds(25, 125, 330, 45);

		refreshBalance();

		headerPanel.add(greetingLabel);
		headerPanel.add(nameLabel);
		headerPanel.add(balanceTitle);
		headerPanel.add(balanceLabel);

		JPanel actionPanel = new JPanel(new GridLayout(1, 2, 12, 12));
		actionPanel.setBackground(BACKGROUND_COLOR);
		actionPanel.setPreferredSize(new Dimension(380, 90));
		actionPanel.setMinimumSize(new Dimension(380, 90));
		actionPanel.setMaximumSize(new Dimension(380, 90));

		RoundedButton btnTransfer = new RoundedButton("Chuyển tiền", PRIMARY_COLOR, 15);
		btnTransfer.addActionListener(e -> handleTransfer());

		RoundedButton btnMore = new RoundedButton("Khác", WARNING_COLOR, 15);
		btnMore.addActionListener(e -> JOptionPane.showMessageDialog(this, "Chức năng đang phát triển", "Thông báo",
				JOptionPane.INFORMATION_MESSAGE));

		actionPanel.add(btnTransfer);
		actionPanel.add(btnMore);

		RoundedPanel transactionSection = new RoundedPanel(15, CARD_BACKGROUND);
		transactionSection.setLayout(null);
		transactionSection.setPreferredSize(new Dimension(380, 100));
		transactionSection.setMinimumSize(new Dimension(380, 100));
		transactionSection.setMaximumSize(new Dimension(380, 100));

		JLabel transactionTitle = new JLabel("Giao dịch gần đây");
		transactionTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
		transactionTitle.setForeground(TEXT_PRIMARY);
		transactionTitle.setBounds(20, 20, 340, 25);

		JLabel transactionSubtitle = new JLabel("Xem tất cả lịch sử giao dịch của bạn");
		transactionSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		transactionSubtitle.setForeground(TEXT_SECONDARY);
		transactionSubtitle.setBounds(20, 50, 340, 20);

		transactionSection.add(transactionTitle);
		transactionSection.add(transactionSubtitle);
		transactionSection.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseClicked(java.awt.event.MouseEvent evt) {
				handleHistory();
			}

			public void mouseEntered(java.awt.event.MouseEvent evt) {
				transactionSection.setCursor(new Cursor(Cursor.HAND_CURSOR));
				transactionSection.setBackground(new Color(249, 250, 251));
			}

			public void mouseExited(java.awt.event.MouseEvent evt) {
				transactionSection.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
				transactionSection.setBackground(CARD_BACKGROUND);
			}
		});

		panel.add(headerPanel);
		panel.add(Box.createRigidArea(new Dimension(0, 20)));
		panel.add(actionPanel);
		panel.add(Box.createRigidArea(new Dimension(0, 20)));
		panel.add(transactionSection);
		panel.add(Box.createVerticalGlue());

		return panel;
	}

	private void handleTransfer() {
		JPanel transferPanel = new JPanel();
		transferPanel.setLayout(new BoxLayout(transferPanel, BoxLayout.Y_AXIS));
		transferPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

		JTextField tfToAccount = createStyledTextField();
		JTextField tfAmount = createStyledTextField();
		JTextField tfDesc = createStyledTextField();

		JLabel label1 = new JLabel("Tài khoản nhận:");
		label1.setFont(new Font("Segoe UI", Font.BOLD, 12));
		JLabel label2 = new JLabel("Số tiền (VNĐ):");
		label2.setFont(new Font("Segoe UI", Font.BOLD, 12));
		JLabel label3 = new JLabel("Nội dung:");
		label3.setFont(new Font("Segoe UI", Font.BOLD, 12));

		transferPanel.add(label1);
		transferPanel.add(Box.createVerticalStrut(8));
		transferPanel.add(tfToAccount);
		transferPanel.add(Box.createVerticalStrut(15));
		transferPanel.add(label2);
		transferPanel.add(Box.createVerticalStrut(8));
		transferPanel.add(tfAmount);
		transferPanel.add(Box.createVerticalStrut(15));
		transferPanel.add(label3);
		transferPanel.add(Box.createVerticalStrut(8));
		transferPanel.add(tfDesc);

		int result = JOptionPane.showConfirmDialog(this, transferPanel, "Chuyển tiền", JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);

		if (result == JOptionPane.OK_OPTION) {
			String toAccountNumber = tfToAccount.getText().trim();
			String amountStr = tfAmount.getText().trim();
			String desc = tfDesc.getText().trim();

			if (toAccountNumber.isEmpty() || amountStr.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
				return;
			}

			// ← CẬP NHẬT: Dùng SessionManager
			String accountNumber = SessionManager.getInstance().getAccountNumber();
			if (toAccountNumber.equals(accountNumber)) {
				JOptionPane.showMessageDialog(this, "Không thể chuyển cho chính mình!");
				return;
			}

			// ← CẬP NHẬT: Thêm sessionId
			String sessionId = SessionManager.getInstance().getSessionId();
			int userId = SessionManager.getInstance().getUserId();
			String response = transactionClient.transfer(sessionId, accountNumber, toAccountNumber, amountStr, userId,
					desc);

			// ← THÊM: Kiểm tra session expired
			if (response.contains("Session invalid or expired")) {
				JOptionPane.showMessageDialog(this, "Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại!");
				handleLogout();
				return;
			}

			JOptionPane.showMessageDialog(this, response);
			refreshBalanceAsync();
		}
	}

	private void handleHistory() {
		// ← CẬP NHẬT: Thêm sessionId
		String sessionId = SessionManager.getInstance().getSessionId();
		int accountId = SessionManager.getInstance().getAccountId();
		String history = transactionClient.getTransactionHistoryByAccountId(sessionId, accountId);

		// ← THÊM: Kiểm tra session expired
		if (history.contains("Session invalid or expired")) {
			JOptionPane.showMessageDialog(this, "Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại!");
			handleLogout();
			return;
		}

		JPanel historyPanel = new JPanel(new BorderLayout(10, 10));
		historyPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
		historyPanel.setBackground(Color.WHITE);

		JLabel titleLabel = new JLabel("Lịch sử giao dịch tài khoản", SwingConstants.CENTER);
		titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
		titleLabel.setForeground(TEXT_PRIMARY);

		JTextArea area = new JTextArea(history);
		area.setEditable(false);
		area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		area.setMargin(new Insets(10, 10, 10, 10));
		area.setBackground(BACKGROUND_COLOR);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);

		JScrollPane scroll = new JScrollPane(area);
		scroll.setPreferredSize(new Dimension(400, 450));
		scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1));

		historyPanel.add(titleLabel, BorderLayout.NORTH);
		historyPanel.add(scroll, BorderLayout.CENTER);

		JOptionPane.showMessageDialog(this, historyPanel, "Lịch sử giao dịch", JOptionPane.PLAIN_MESSAGE);
	}

	private JPanel createCardPanel() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(BACKGROUND_COLOR);
		panel.setBorder(new EmptyBorder(20, 20, 20, 20));

		JLabel titleLabel = new JLabel("Thẻ của tôi");
		titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
		titleLabel.setForeground(TEXT_PRIMARY);
		titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		// ← CẬP NHẬT: Thêm sessionId
		String sessionId = SessionManager.getInstance().getSessionId();
		int accountId = SessionManager.getInstance().getAccountId();
		String cardInfo = cardClient.getCardByAccountId(sessionId, accountId);

		// ← THÊM: Kiểm tra session expired
		if (cardInfo != null && cardInfo.contains("Session invalid or expired")) {
			JOptionPane.showMessageDialog(this, "Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại!");
			handleLogout();
			return panel;
		}

		boolean hasCard = cardInfo != null && !cardInfo.startsWith("Không tìm thấy");

		panel.add(titleLabel);
		panel.add(Box.createRigidArea(new Dimension(0, 25)));

		if (hasCard) {
			RoundedGradientPanel cardDisplay = createCardDisplay(cardInfo);
			cardDisplay.setAlignmentX(Component.LEFT_ALIGNMENT);
			cardDisplay.setPreferredSize(new Dimension(380, 240));
			cardDisplay.setMinimumSize(new Dimension(380, 240));
			cardDisplay.setMaximumSize(new Dimension(380, 240));

			RoundedButton btnCardHistory = new RoundedButton("Lịch sử giao dịch thẻ", PRIMARY_COLOR, 15);
			btnCardHistory.setAlignmentX(Component.LEFT_ALIGNMENT);
			btnCardHistory.setPreferredSize(new Dimension(380, 50));
			btnCardHistory.setMinimumSize(new Dimension(380, 50));
			btnCardHistory.setMaximumSize(new Dimension(380, 50));
			btnCardHistory.addActionListener(e -> {
				// ← CẬP NHẬT: Thêm sessionId
				String sid = SessionManager.getInstance().getSessionId();
				int cid = SessionManager.getInstance().getCardId();
				String history = transactionClient.getTransactionHistoryByCardId(sid, cid);

				// ← THÊM: Kiểm tra session expired
				if (history.contains("Session invalid or expired")) {
					JOptionPane.showMessageDialog(this, "Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại!");
					handleLogout();
					return;
				}

				JTextArea area = new JTextArea(history);
				area.setEditable(false);
				area.setFont(new Font("Monospaced", Font.PLAIN, 12));
				area.setMargin(new Insets(10, 10, 10, 10));
				JScrollPane scroll = new JScrollPane(area);
				scroll.setPreferredSize(new Dimension(360, 450));
				JOptionPane.showMessageDialog(this, scroll, "Lịch sử thẻ", JOptionPane.PLAIN_MESSAGE);
			});

			panel.add(cardDisplay);
			panel.add(Box.createRigidArea(new Dimension(0, 25)));
			panel.add(btnCardHistory);
		} else {
			RoundedPanel noCardPanel = new RoundedPanel(15, CARD_BACKGROUND);
			noCardPanel.setLayout(null);
			noCardPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
			noCardPanel.setPreferredSize(new Dimension(380, 280));
			noCardPanel.setMinimumSize(new Dimension(380, 280));
			noCardPanel.setMaximumSize(new Dimension(380, 280));

			JLabel iconLabel = new JLabel("💳", SwingConstants.CENTER);
			iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
			iconLabel.setBounds(0, 30, 380, 80);

			JLabel lblNoCard = new JLabel("Chưa có thẻ ATM", SwingConstants.CENTER);
			lblNoCard.setFont(new Font("Segoe UI", Font.BOLD, 20));
			lblNoCard.setForeground(TEXT_PRIMARY);
			lblNoCard.setBounds(0, 120, 380, 30);

			JLabel subtitle = new JLabel("Mở thẻ ngay để sử dụng dịch vụ", SwingConstants.CENTER);
			subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
			subtitle.setForeground(TEXT_SECONDARY);
			subtitle.setBounds(0, 155, 380, 20);

			RoundedButton btnAddCard = new RoundedButton("Mở thẻ mới", SUCCESS_COLOR, 12);
			btnAddCard.setBounds(90, 200, 200, 45);
			btnAddCard.addActionListener(e -> handleAddCard());

			noCardPanel.add(iconLabel);
			noCardPanel.add(lblNoCard);
			noCardPanel.add(subtitle);
			noCardPanel.add(btnAddCard);

			panel.add(noCardPanel);
		}

		panel.add(Box.createVerticalGlue());
		return panel;
	}

	private void handleAddCard() {
		JTextField pinField = createStyledTextField();
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBorder(new EmptyBorder(10, 10, 10, 10));

		JLabel label = new JLabel("Nhập mã PIN (ít nhất 6 số):");
		label.setFont(new Font("Segoe UI", Font.BOLD, 12));
		panel.add(label);
		panel.add(Box.createVerticalStrut(10));
		panel.add(pinField);

		int result = JOptionPane.showConfirmDialog(this, panel, "Mở thẻ mới", JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);

		if (result == JOptionPane.OK_OPTION) {
			String pin = pinField.getText();
			if (pin != null && pin.matches("\\d{6,}")) {
				// ← CẬP NHẬT: Thêm sessionId
				String sessionId = SessionManager.getInstance().getSessionId();
				int accountId = SessionManager.getInstance().getAccountId();
				String res = cardClient.openCard(sessionId, accountId, pin);

				// ← THÊM: Kiểm tra session expired
				if (res.contains("Session invalid or expired")) {
					JOptionPane.showMessageDialog(this, "Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại!");
					handleLogout();
					return;
				}

				JOptionPane.showMessageDialog(this, res);
				cardPanel = createCardPanel();
				centerPanel.add(cardPanel, "CARD");
				cardLayout.show(centerPanel, "CARD");
				centerPanel.revalidate();
				centerPanel.repaint();
			} else {
				JOptionPane.showMessageDialog(this, "PIN không hợp lệ, cần ít nhất 6 số!");
			}
		}
	}

	private RoundedGradientPanel createCardDisplay(String cardInfo) {
		RoundedGradientPanel card = new RoundedGradientPanel(20, new Color(30, 30, 50), new Color(60, 50, 90));
		card.setLayout(null);

		JPanel chipPanel = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(new Color(255, 215, 0, 80));
				g2.fillRoundRect(0, 0, 50, 40, 8, 8);
				g2.setColor(new Color(255, 215, 0));
				g2.drawRoundRect(0, 0, 49, 39, 8, 8);
			}
		};
		chipPanel.setOpaque(false);
		chipPanel.setBounds(30, 25, 50, 40);

		JLabel bankName = new JLabel("BANK APP");
		bankName.setFont(new Font("Segoe UI", Font.BOLD, 16));
		bankName.setForeground(new Color(255, 255, 255, 230));
		bankName.setBounds(30, 75, 150, 25);

		JLabel atmLabel = new JLabel("ATM CARD");
		atmLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		atmLabel.setForeground(new Color(255, 255, 255, 150));
		atmLabel.setBounds(30, 95, 150, 15);

		JLabel contactlessIcon = new JLabel("NFC");
		contactlessIcon.setFont(new Font("Segoe UI", Font.BOLD, 16));
		contactlessIcon.setForeground(new Color(255, 255, 255, 180));
		contactlessIcon.setBounds(320, 30, 50, 30);

		JLabel cardNumber = new JLabel(maskCardNumber(cardInfo));
		cardNumber.setFont(new Font("Courier New", Font.BOLD, 18));
		cardNumber.setForeground(Color.WHITE);
		cardNumber.setBounds(30, 140, 320, 25);

		JLabel holderLabel = new JLabel("CARD HOLDER");
		holderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 9));
		holderLabel.setForeground(new Color(255, 255, 255, 160));
		holderLabel.setBounds(30, 178, 200, 12);

		// ← CẬP NHẬT: Dùng SessionManager
		JLabel cardHolder = new JLabel(SessionManager.getInstance().getCustomerName().toUpperCase());
		cardHolder.setFont(new Font("Segoe UI", Font.BOLD, 13));
		cardHolder.setForeground(Color.WHITE);
		cardHolder.setBounds(30, 190, 200, 20);

		JLabel validLabel = new JLabel("VALID THRU");
		validLabel.setFont(new Font("Segoe UI", Font.PLAIN, 9));
		validLabel.setForeground(new Color(255, 255, 255, 160));
		validLabel.setBounds(265, 178, 70, 12);

		JLabel validDate = new JLabel("12/28");
		validDate.setFont(new Font("Courier New", Font.BOLD, 13));
		validDate.setForeground(Color.WHITE);
		validDate.setBounds(265, 190, 70, 20);

		JLabel cardType = new JLabel("VISA");
		cardType.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 20));
		cardType.setForeground(new Color(255, 255, 255, 200));
		cardType.setBounds(305, 190, 60, 25);

		card.add(chipPanel);
		card.add(bankName);
		card.add(atmLabel);
		card.add(contactlessIcon);
		card.add(cardNumber);
		card.add(holderLabel);
		card.add(cardHolder);
		card.add(validLabel);
		card.add(validDate);
		card.add(cardType);

		return card;
	}

	private String maskCardNumber(String cardInfo) {
		String[] parts = cardInfo.split(" ");
		if (parts.length > 0) {
			String num = parts[0];
			if (num.length() > 8) {
				return num.substring(0, 4) + " •••• •••• " + num.substring(num.length() - 4);
			}
		}
		return "•••• •••• •••• ••••";
	}

	private JPanel createUserPanel() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(BACKGROUND_COLOR);
		panel.setBorder(new EmptyBorder(20, 20, 20, 20));

		JLabel titleLabel = new JLabel("Tài khoản");
		titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
		titleLabel.setForeground(TEXT_PRIMARY);
		titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		RoundedPanel infoCard = new RoundedPanel(15, CARD_BACKGROUND);
		infoCard.setLayout(null);
		infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
		infoCard.setPreferredSize(new Dimension(380, 160));
		infoCard.setMinimumSize(new Dimension(380, 160));
		infoCard.setMaximumSize(new Dimension(380, 160));

		// ← CẬP NHẬT: Dùng SessionManager
		JLabel nameLabel = new JLabel(SessionManager.getInstance().getCustomerName(), SwingConstants.CENTER);
		nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
		nameLabel.setForeground(TEXT_PRIMARY);
		nameLabel.setBounds(0, 95, 380, 30);

		infoCard.add(nameLabel);

		RoundedButton btnChangePass = new RoundedButton("Đổi mật khẩu", Color.WHITE, 12);
		btnChangePass.setForeground(TEXT_PRIMARY);
		btnChangePass.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 2));
		btnChangePass.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnChangePass.setPreferredSize(new Dimension(380, 50));
		btnChangePass.setMinimumSize(new Dimension(380, 50));
		btnChangePass.setMaximumSize(new Dimension(380, 50));
		btnChangePass.addActionListener(e -> JOptionPane.showMessageDialog(this,
				"Chức năng đổi mật khẩu (triển khai sau)", "Thông báo", JOptionPane.INFORMATION_MESSAGE));

		RoundedButton btnSupport = new RoundedButton("Hỗ trợ khách hàng", Color.WHITE, 12);
		btnSupport.setForeground(TEXT_PRIMARY);
		btnSupport.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 2));
		btnSupport.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnSupport.setPreferredSize(new Dimension(380, 50));
		btnSupport.setMinimumSize(new Dimension(380, 50));
		btnSupport.setMaximumSize(new Dimension(380, 50));
		btnSupport.addActionListener(e -> JOptionPane.showMessageDialog(this,
				"Hotline: 1900-xxxx\nEmail: support@bankapp.com", "Hỗ trợ", JOptionPane.INFORMATION_MESSAGE));

		RoundedButton btnLogout = new RoundedButton("Đăng xuất", DANGER_COLOR, 12);
		btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnLogout.setPreferredSize(new Dimension(380, 50));
		btnLogout.setMinimumSize(new Dimension(380, 50));
		btnLogout.setMaximumSize(new Dimension(380, 50));
		btnLogout.addActionListener((ActionEvent e) -> handleLogout()); // ← CẬP NHẬT

		panel.add(titleLabel);
		panel.add(Box.createRigidArea(new Dimension(0, 25)));
		panel.add(infoCard);
		panel.add(Box.createRigidArea(new Dimension(0, 20)));
		panel.add(btnChangePass);
		panel.add(Box.createRigidArea(new Dimension(0, 12)));
		panel.add(btnSupport);
		panel.add(Box.createRigidArea(new Dimension(0, 30)));
		panel.add(btnLogout);
		panel.add(Box.createVerticalGlue());

		return panel;
	}

	// ← THÊM: Handle logout với session
	private void handleLogout() {
		String sessionId = SessionManager.getInstance().getSessionId();
		if (sessionId != null && !sessionId.isEmpty()) {
			String result = authClient.logout(sessionId);
			System.out.println("[DEBUG] Logout result: " + result);
		}
		SessionManager.getInstance().clearSession();
		dispose();
		new LoginFrame();
	}

	private JPanel createBottomNav() {
		JPanel nav = new JPanel(null);
		nav.setBackground(CARD_BACKGROUND);
		nav.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)));
		nav.setPreferredSize(new Dimension(420, 75));

		JButton btnMain = createNavButton("🏠", "Trang chủ");
		JButton btnCard = createNavButton("💳", "Thẻ");
		JButton btnUser = createNavButton("👤", "Cá nhân");

		btnMain.setBounds(0, 0, 140, 75);
		btnCard.setBounds(140, 0, 140, 75);
		btnUser.setBounds(280, 0, 140, 75);

		btnMain.addActionListener(e -> {
			cardLayout.show(centerPanel, "MAIN");
			refreshBalanceAsync();
		});
		btnCard.addActionListener(e -> cardLayout.show(centerPanel, "CARD"));
		btnUser.addActionListener(e -> cardLayout.show(centerPanel, "USER"));

		nav.add(btnMain);
		nav.add(btnCard);
		nav.add(btnUser);

		return nav;
	}

	private JButton createNavButton(String icon, String text) {
		JButton btn = new JButton("<html><center><div style='font-size:24px'>" + icon
				+ "</div><div style='font-size:11px; margin-top:5px'>" + text + "</div></center></html>");
		btn.setForeground(TEXT_SECONDARY);
		btn.setBackground(CARD_BACKGROUND);
		btn.setBorderPainted(false);
		btn.setFocusPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setContentAreaFilled(true);
		btn.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseEntered(java.awt.event.MouseEvent evt) {
				btn.setForeground(PRIMARY_COLOR);
				btn.setBackground(new Color(249, 250, 251));
			}

			public void mouseExited(java.awt.event.MouseEvent evt) {
				btn.setForeground(TEXT_SECONDARY);
				btn.setBackground(CARD_BACKGROUND);
			}
		});
		return btn;
	}

	private JTextField createStyledTextField() {
		JTextField field = new JTextField();
		field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 2),
				new EmptyBorder(10, 12, 10, 12)));
		field.setPreferredSize(new Dimension(280, 40));
		field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		return field;
	}

	private void refreshBalance() {
		try {
			// ← CẬP NHẬT: Thêm sessionId
			String sessionId = SessionManager.getInstance().getSessionId();
			String accountNumber = SessionManager.getInstance().getAccountNumber();
			String balance = accountClient.getBalance(sessionId, accountNumber);

			// ← THÊM: Kiểm tra session expired
			if (balance.contains("Session invalid or expired")) {
				balanceLabel.setText("Hết hạn");
				return;
			}

			balanceLabel.setText(formatMoney(balance) + " ₫");
		} catch (Exception ex) {
			balanceLabel.setText("Lỗi");
		}
	}

	private void refreshBalanceAsync() {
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
					String b = get();
					if (b.contains("Session invalid or expired")) {
						balanceLabel.setText("Hết hạn");
						JOptionPane.showMessageDialog(MainFrame.this,
								"Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại!");
						handleLogout();
						return;
					}
					balanceLabel.setText(formatMoney(b) + " ₫");
				} catch (Exception e) {
					balanceLabel.setText("Lỗi");
				}
			}
		}.execute();
	}

	class RoundedPanel extends JPanel {
		private int radius;
		private Color bgColor;

		public RoundedPanel(int radius, Color bgColor) {
			this.radius = radius;
			this.bgColor = bgColor;
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g;
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(bgColor);
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
		}
	}

	class RoundedGradientPanel extends JPanel {
		private int radius;
		private Color color1, color2;

		public RoundedGradientPanel(int radius, Color color1, Color color2) {
			this.radius = radius;
			this.color1 = color1;
			this.color2 = color2;
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g;
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
			g2.setPaint(gp);
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
		}
	}

	class RoundedButton extends JButton {
		private int radius;
		private Color bgColor;

		public RoundedButton(String text, Color bgColor, int radius) {
			super(text);
			this.bgColor = bgColor;
			this.radius = radius;
			setFont(new Font("Segoe UI", Font.BOLD, 14));
			setForeground(Color.WHITE);
			setBorderPainted(false);
			setFocusPainted(false);
			setContentAreaFilled(false);
			setCursor(new Cursor(Cursor.HAND_CURSOR));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g;
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			if (getModel().isPressed()) {
				g2.setColor(bgColor.darker());
			} else if (getModel().isRollover()) {
				g2.setColor(bgColor.brighter());
			} else {
				g2.setColor(bgColor);
			}

			g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
			super.paintComponent(g);
		}
	}
}