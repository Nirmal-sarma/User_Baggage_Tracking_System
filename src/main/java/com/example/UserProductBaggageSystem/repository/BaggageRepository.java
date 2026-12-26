package com.example.UserProductBaggageSystem.repository;

import com.example.UserProductBaggageSystem.entity.Baggage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface BaggageRepository extends JpaRepository<Baggage, String>, JpaSpecificationExecutor<Baggage> {
    List<Baggage> findByUser_UserId(String userId);
}