package com.example.FoodRescue.repository;

import com.example.FoodRescue.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByUserUsernameOrderByCreatedAtDesc(String username, Pageable pageable);

    List<Notification> findByUserIdAndReadFlagFalse(Long userId);
}