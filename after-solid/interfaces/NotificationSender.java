package interfaces;

import model.Member;

/** Delivers a library message to a member. */
public interface NotificationSender {
    void sendNotification(Member member, String message);
}
