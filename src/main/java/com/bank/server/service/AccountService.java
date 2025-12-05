package com.bank.server.service;

import com.bank.server.dao.AccountDAO;
import com.bank.server.model.Account;

import java.math.BigDecimal;
import java.sql.SQLException;

public class AccountService {
    private final AccountDAO accountDAO = new AccountDAO();

    public Account getAccountById(int accountId) throws SQLException {
        return accountDAO.getAccountById(accountId);
    }
    
    public Account getAccountByAccountNumber(String accountNumber) throws SQLException {
        return accountDAO.getAccountByAccountNumber(accountNumber);
    }

    public BigDecimal getBalanceByAccountNumber(String accountNumber) throws SQLException {
        Account acc = getAccountByAccountNumber(accountNumber);
        return acc != null ? acc.getBalance() : null;
    }

    public void updateBalance(String accountNumber, BigDecimal newBalance) throws SQLException {
        accountDAO.updateAccountBalance(accountNumber, newBalance);
    }
    
    public void deleteAccount(int accountId) throws SQLException {
        accountDAO.deleteAccount(accountId);
    }
}