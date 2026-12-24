package interfaces;

import model.Member;

/** Delivers a message to a member without exposing the delivery channel. */
public interface NotificationService {
    void send(Member member, String message);
}
