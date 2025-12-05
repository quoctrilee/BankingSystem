package com.bank.client;

import java.io.*;
import java.net.Socket;

public class AuthClient {
    private String host;
    private int port;

    public AuthClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String register(String name, String dob, String address, String phone, String email, String identity, String accountNumber, String password) {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            StringBuilder sb = new StringBuilder();
            sb.append("REGISTER|")
              .append(name).append("|")
              .append(dob).append("|")
              .append(address).append("|")
              .append(phone).append("|")
              .append(email).append("|")
              .append(identity).append("|")
              .append(accountNumber).append("|")
              .append(password);

            out.println(sb.toString());
            return in.readLine();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "Cannot connect to server: " + ex.getMessage();
        }
    }

    // ← CẬP NHẬT: Thêm deviceType và deviceInfo
    public String[] loginWithInfo(String phone, String password) {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String phoneTrim = phone != null ? phone.trim() : "";
            String passwordTrim = password != null ? password.trim() : "";
            
            // ← THÊM: Device info
            String deviceType = "APP";
            String deviceInfo = System.getProperty("os.name") + " " + System.getProperty("os.version");

            StringBuilder sb = new StringBuilder();
            sb.append("LOGIN|")
              .append(phoneTrim).append("|")
              .append(passwordTrim).append("|")
              .append(deviceType).append("|")
              .append(deviceInfo);
            
            out.println(sb.toString());
            String result = in.readLine();
            if (result == null) return new String[]{"ERROR", "No response from server"};
            
            // ← Response format: LOGIN_SUCCESS|userId|accountId|cardId|customerName|accountNumber|sessionId
            return result.split("\\|");
        } catch (Exception ex) {
            ex.printStackTrace();
            return new String[]{"ERROR", "Cannot connect to server: " + ex.getMessage()};
        }
    }
    
    // ← THÊM: Logout method
    public String logout(String sessionId) {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.println("LOGOUT|" + sessionId);
            return in.readLine();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "Cannot connect to server: " + ex.getMessage();
        }
    }
    
    public String changePassword(String phone, String oldPassword, String newPassword) {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            StringBuilder sb = new StringBuilder();
            sb.append("CHANGEPASSWORD|").append(phone).append("|").append(oldPassword).append("|").append(newPassword);
            out.println(sb.toString());
            return in.readLine();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "Cannot connect to server: " + ex.getMessage();
        }
    }
}