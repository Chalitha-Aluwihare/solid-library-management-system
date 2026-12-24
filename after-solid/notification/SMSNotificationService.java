package notification;

import interfaces.NotificationService;
import model.Member;

/** Prints a preview of a text message to the member's phone. */
public class SMSNotificationService implements NotificationService {
    @Override
    public void send(Member member, String message) {
        System.out.println("[SMS] " + member.getPhone() + " | " + message);
    }
}
