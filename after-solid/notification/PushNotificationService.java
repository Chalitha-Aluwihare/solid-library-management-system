package notification;

import interfaces.NotificationService;
import model.Member;

/** Prints a preview of a push message to the member's account. */
public class PushNotificationService implements NotificationService {
    @Override
    public void send(Member member, String message) {
        System.out.println("[Push] " + member.getId() + " | " + message);
    }
}
