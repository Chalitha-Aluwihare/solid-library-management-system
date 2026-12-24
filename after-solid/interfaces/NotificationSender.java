package interfaces;

import model.Member;

/**
 * ISP — Segregated messaging contract extracted from {@code LibraryOperations}.
 */
public interface NotificationSender {
    void sendNotification(Member member, String message);
}
