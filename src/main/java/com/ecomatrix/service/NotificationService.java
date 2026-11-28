package com.ecomatrix.service;
import com.ecomatrix.entity.Notification;
import com.ecomatrix.entity.User;
import com.ecomatrix.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    public NotificationService(NotificationRepository notificationRepository) { this.notificationRepository = notificationRepository; }

    public void notify(User recipient, String title, String body, String type) {
        notificationRepository.save(new Notification(recipient, title, body, type));
    }
    public List<Notification> findForUser(User user) { return notificationRepository.findByRecipientOrderByCreatedAtDesc(user); }
    public long unreadCount(User user) { return notificationRepository.countByRecipientAndUnreadTrue(user); }
    public void markAllRead(User user) {
        List<Notification> all = findForUser(user);
        all.forEach(n -> n.setUnread(false));
        notificationRepository.saveAll(all);
    }
}
