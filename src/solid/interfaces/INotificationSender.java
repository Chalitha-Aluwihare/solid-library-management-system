package solid.interfaces;

import solid.model.Member;

/**
 * Strategy interface for sending patron notifications across any delivery channel.
 *
 * <p><strong>OCP &amp; DIP:</strong> High-level services depend on this abstraction so email, SMS,
 * push, or future channels can be plugged in without modifying service code.
 */
public interface INotificationSender {
    void sendNotification(Member recipient, String message);

    String getChannelName();
}
