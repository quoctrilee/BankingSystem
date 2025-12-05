package com.bank.client.app;

import com.bank.client.AuthClient;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordFrame extends JFrame {
    private JTextField phoneField = new JTextField();
    private JPasswordField oldPassField = new JPasswordField();
    private JPasswordField newPassField = new JPasswordField();
    private JPasswordField confirmPassField = new JPasswordField();
    private AuthClient authClient = new AuthClient("localhost", 9999);

    public ChangePasswordFrame() {
        setTitle("Đổi mật khẩu");
        setSize(350, 250);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel pnl = new JPanel(new GridLayout(5, 2, 5, 5));
        pnl.add(new JLabel("Số điện thoại:"));
        pnl.add(phoneField);
        pnl.add(new JLabel("Mật khẩu cũ:"));
        pnl.add(oldPassField);
        pnl.add(new JLabel("Mật khẩu mới:"));
        pnl.add(newPassField);
        pnl.add(new JLabel("Nhập lại mật khẩu mới:"));
        pnl.add(confirmPassField);

        JButton submitBtn = new JButton("Đổi mật khẩu");
        pnl.add(new JLabel());
        pnl.add(submitBtn);

        add(pnl);

        submitBtn.addActionListener(e -> doChangePassword());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void doChangePassword() {
        String phone = phoneField.getText().trim();
        String oldPass = new String(oldPassField.getPassword());
        String newPass = new String(newPassField.getPassword());
        String confirmPass = new String(confirmPassField.getPassword());

        if (phone.isEmpty() || oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ thông tin!");
            return;
        }
        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Nhập lại mật khẩu mới không khớp!");
            return;
        }
        String result = authClient.changePassword(phone, oldPass, newPass);
        JOptionPane.showMessageDialog(this, result);
        if (result.toLowerCase().contains("success")) {
            dispose();
        }
    }
}