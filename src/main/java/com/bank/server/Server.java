package com.bank.server;

import com.bank.server.service.AuthService;

import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(9999);
        System.out.println("Server listening on port 9999...");
        AuthService authService = new AuthService();

        while (true) {
            Socket socket = serverSocket.accept();
            new ClientHandler(socket, authService).start();
        }
    }
}