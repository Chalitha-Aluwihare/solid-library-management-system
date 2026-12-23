package solid.strategy;

import solid.interfaces.INotificationSender;
import solid.model.Member;

/**
 * Email delivery strategy for library notifications.
 *
 * <p><strong>OCP &amp; DIP:</strong> Implements {@link INotificationSender} so email delivery is
 * pluggable and isolated from loan coordination logic.
 */
public class EmailNotificationSender implements INotificationSender {

    @Override
    public void sendNotification(Member recipient, String message) {
        if (recipient == null) {
            throw new IllegalArgumentException("Recipient must not be null.");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Notification message must not be blank.");
        }
        System.out.println("[Email] To: " + recipient.getEmail() + " | " + message);
    }

    @Override
    public String getChannelName() {
        return "Email";
    }
}
