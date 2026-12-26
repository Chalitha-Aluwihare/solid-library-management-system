package interfaces;

import model.Member;

public interface NotificationSender {
    void sendNotification(Member member, String message);
}
