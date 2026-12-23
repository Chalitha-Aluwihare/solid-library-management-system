package solid.strategy;

import solid.interfaces.INotificationSender;
import solid.model.Member;

/**
 * SMS delivery strategy for library notifications.
 *
 * <p><strong>OCP &amp; DIP:</strong> Swappable with any other {@link INotificationSender} without
 * changing {@code LoanService}.
 */
public class SMSNotificationSender implements INotificationSender {

    @Override
    public void sendNotification(Member recipient, String message) {
        if (recipient == null) {
            throw new IllegalArgumentException("Recipient must not be null.");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Notification message must not be blank.");
        }
        System.out.println("[SMS] To: " + recipient.getPhone() + " | " + message);
    }

    @Override
    public String getChannelName() {
        return "SMS";
    }
}
