package com.io.stud.studio.home.repository;

import com.io.stud.studio.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByUserIdAndReadFalse(Long userId);
}
