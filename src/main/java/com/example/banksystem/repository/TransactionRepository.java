package com.example.banksystem.repository;




import com.example.banksystem.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Custom query method to get all transactions for a user
    List<Transaction> findByUserId(Long userId);
}

