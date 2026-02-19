package com.example.banksystem.repository;

import com.example.banksystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    // Custom query method to find user by username
    User findByUsername(String username);
}

