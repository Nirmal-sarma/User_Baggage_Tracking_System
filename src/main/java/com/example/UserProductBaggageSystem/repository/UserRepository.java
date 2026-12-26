package com.example.UserProductBaggageSystem.repository;

import com.example.UserProductBaggageSystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
    boolean existsByEmailIgnoreCase(String email);
}