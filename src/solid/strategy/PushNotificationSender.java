package solid.strategy;

import solid.interfaces.INotificationSender;
import solid.model.Member;

/**
 * Mobile push delivery strategy for library notifications.
 *
 * <p><strong>OCP &amp; DIP:</strong> Demonstrates adding a third notification channel cleanly via
 * composition instead of modifying existing classes.
 */
public class PushNotificationSender implements INotificationSender {

    @Override
    public void sendNotification(Member recipient, String message) {
        if (recipient == null) {
            throw new IllegalArgumentException("Recipient must not be null.");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Notification message must not be blank.");
        }
        System.out.println("[Push] Device(" + recipient.getMemberId() + ") | " + message);
    }

    @Override
    public String getChannelName() {
        return "Push";
    }
}
