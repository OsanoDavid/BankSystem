package com.example.banksystem.service;

import com.example.banksystem.model.User;
import com.example.banksystem.model.Transaction;
import com.example.banksystem.repository.UserRepository;
import com.example.banksystem.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Required for safe transfers

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BankService {
    private final UserRepository userRepo;
    private final TransactionRepository txRepo;

    public BankService(UserRepository userRepo, TransactionRepository txRepo) {
        this.userRepo = userRepo;
        this.txRepo = txRepo;
    }

    // ✅ Register new user - Check if exists first!
    public boolean register(String username, String password) {
        if (userRepo.findByUsername(username) != null) {
            return false; // Registration failed
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setBalance(0.0);
        userRepo.save(user);
        return true;
    }

    public User login(String username, String password) {
        User user = userRepo.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    @Transactional
    public void deposit(User user, double amount) {
        user.setBalance(user.getBalance() + amount);
        userRepo.save(user);
        recordTransaction(user, "DEPOSIT", amount, "Deposited cash");
    }

    @Transactional
    public void withdraw(User user, double amount) {
        if (amount > 0 && amount <= user.getBalance()) {
            user.setBalance(user.getBalance() - amount);
            userRepo.save(user);
            recordTransaction(user, "WITHDRAW", amount, "Withdrew cash");
        }
    }

    // ✅ Implement the transfer logic using the recipient's username
    @Transactional
    public boolean transferByUsername(User sender, String recipientUsername, double amount) {
        User recipient = userRepo.findByUsername(recipientUsername);

        if (recipient != null && !sender.getUsername().equals(recipientUsername) && amount <= sender.getBalance()) {
            sender.setBalance(sender.getBalance() - amount);
            recipient.setBalance(recipient.getBalance() + amount);

            userRepo.save(sender);
            userRepo.save(recipient);

            recordTransaction(sender, "TRANSFER", amount, "Sent to " + recipientUsername);
            recordTransaction(recipient, "TRANSFER", amount, "Received from " + sender.getUsername());
            return true;
        }
        return false;
    }

    public List<Transaction> getTransactions(User user) {
        return txRepo.findByUserId(user.getId());
    }

    private void recordTransaction(User user, String type, double amount, String details) {
        Transaction tx = new Transaction();
        tx.setUser(user);
        tx.setType(type);
        tx.setAmount(amount);
        tx.setDetails(details);
        tx.setTimestamp(LocalDateTime.now());
        txRepo.save(tx);
    }
}