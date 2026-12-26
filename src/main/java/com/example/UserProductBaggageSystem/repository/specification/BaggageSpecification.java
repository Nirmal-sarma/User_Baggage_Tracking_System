package com.example.UserProductBaggageSystem.repository.specification;

import com.example.UserProductBaggageSystem.entity.Baggage;
import com.example.UserProductBaggageSystem.entity.BaggageStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class BaggageSpecification {

    private BaggageSpecification() {}

    public static Specification<Baggage> filter(BaggageStatus status, String location, String userId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (location != null && !location.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("location")), "%" + location.trim().toLowerCase() + "%"));
            }
            if (userId != null && !userId.isBlank()) {
                predicates.add(cb.equal(root.get("user").get("userId"), userId.trim()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}