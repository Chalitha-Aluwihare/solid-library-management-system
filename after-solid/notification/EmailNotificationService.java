package notification;

import interfaces.NotificationService;
import model.Member;

/** Prints a preview of an email to the member's address. */
public class EmailNotificationService implements NotificationService {
    @Override
    public void send(Member member, String message) {
        System.out.println("[Email] " + member.getEmail() + " | " + message);
    }
}
