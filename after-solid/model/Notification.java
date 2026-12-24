package model;

/** Records a message and its recipient. */
public class Notification {
    private final Member recipient;
    private final String message;

    public Notification(Member recipient, String message) {
        this.recipient = recipient;
        this.message = message;
    }

    public Member getRecipient() {
        return recipient;
    }

    public String getMessage() {
        return message;
    }
}
