package com.bank.client;

import java.io.*;
import java.net.Socket;

public class AccountClient {
    private String host;
    private int port;

    public AccountClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    // ← CẬP NHẬT: Thêm sessionId
    public String getBalance(String sessionId, String accountNumber) {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.println("GET_BALANCE|" + sessionId + "|" + accountNumber);
            return in.readLine();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "Error: " + ex.getMessage();
        }
    }

    // ← CẬP NHẬT: Thêm sessionId
    public String getAccountInfo(String sessionId, int accountId) {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.println("GET_ACCOUNT|" + sessionId + "|" + accountId);
            return in.readLine();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "Error: " + ex.getMessage();
        }
    }
}