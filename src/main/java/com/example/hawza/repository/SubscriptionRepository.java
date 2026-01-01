package com.example.hawza.repository;

import com.example.hawza.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    boolean existsByEmail(String email);


    @Query(value = "SELECT DATE(created_at) AS date, COUNT(*) AS count " +
            "FROM subscription " +
            "WHERE created_at >= CURRENT_DATE - INTERVAL '30 days' " +
            "GROUP BY DATE(created_at) " +
            "ORDER BY DATE(created_at)", nativeQuery = true)
    List<Object[]> findSubscriberGrowth();

}
