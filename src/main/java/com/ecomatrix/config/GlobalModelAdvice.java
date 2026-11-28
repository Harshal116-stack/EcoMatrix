package com.ecomatrix.config;
import com.ecomatrix.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {
    private final NotificationService notificationService;
    public GlobalModelAdvice(NotificationService notificationService) { this.notificationService = notificationService; }

    @ModelAttribute
    public void addGlobals(@AuthenticationPrincipal CustomUserDetails principal, org.springframework.ui.Model model) {
        if (principal != null) {
            model.addAttribute("currentUser", principal.getUser());
            model.addAttribute("unreadCount", notificationService.unreadCount(principal.getUser()));
        }
    }
}
