package com.ecomatrix.repository;
import com.ecomatrix.entity.Notification;
import com.ecomatrix.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientOrderByCreatedAtDesc(User recipient);
    long countByRecipientAndUnreadTrue(User recipient);
}
