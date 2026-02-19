package com.example.banksystem.controller;

import com.example.banksystem.model.User;
import com.example.banksystem.service.BankService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BankController {
    private final BankService bankService;

    public BankController(BankService bankService) {
        this.bankService = bankService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/";

        // Refresh user from DB to show updated balance
        User refreshedUser = bankService.login(user.getUsername(), user.getPassword());
        model.addAttribute("user", refreshedUser);
        return "dashboard";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password, RedirectAttributes ra) {
        bankService.register(username, password);
        ra.addFlashAttribute("message", "Registered successfully! Please login.");
        return "redirect:/";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, RedirectAttributes ra) {
        User user = bankService.login(username, password);
        if (user != null) {
            session.setAttribute("loggedInUser", user);
            ra.addFlashAttribute("message", "Login successful! Welcome back.");
            return "redirect:/dashboard";
        }
        ra.addFlashAttribute("error", "Incorrect username or password!");
        return "redirect:/";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestParam double amount, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null && amount > 0) {
            bankService.deposit(user, amount);
            ra.addFlashAttribute("message", "Deposited successfully!");
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestParam double amount, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            if (amount > user.getBalance()) {
                ra.addFlashAttribute("error", "Insufficient funds!");
            } else if (amount <= 0) {
                ra.addFlashAttribute("error", "Invalid amount!");
            } else {
                bankService.withdraw(user, amount);
                ra.addFlashAttribute("message", "Withdrawal successful!");
            }
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestParam String recipient, @RequestParam double amount, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            boolean success = bankService.transferByUsername(user, recipient, amount);
            if (success) {
                ra.addFlashAttribute("message", "Transferred successfully!");
            } else {
                ra.addFlashAttribute("error", "Transfer failed! Check recipient username or your balance.");
            }
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/transactions")
    public String transactions(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/";

        model.addAttribute("transactions", bankService.getTransactions(user));
        return "transactions";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}