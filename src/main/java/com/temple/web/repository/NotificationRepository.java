package com.temple.web.repository;
import com.temple.web.entity.NotificationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<NotificationItem, Long> {
    List<NotificationItem> findByIsActiveTrueOrderByCreatedAtDesc();
}
