package strategy;

import interfaces.NotificationSender;
import model.Member;
import model.Notification;
import repo.LibraryDatabase;

/**
 * Console-based notification sender implementing the segregated {@link NotificationSender} interface.
 */
public class ConsoleNotificationSender implements NotificationSender {
    private final LibraryDatabase db;

    public ConsoleNotificationSender(LibraryDatabase db) {
        this.db = db;
    }

    @Override
    public void sendNotification(Member member, String message) {
        db.getNotifications().add(new Notification(member, message));
        if (member.getChannel().equals("EMAIL")) {
            System.out.println("[Email] " + member.getEmail() + " | " + message);
        } else if (member.getChannel().equals("SMS")) {
            System.out.println("[SMS] " + member.getPhone() + " | " + message);
        } else {
            System.out.println("[Push] " + member.getId() + " | " + message);
        }
    }
}
