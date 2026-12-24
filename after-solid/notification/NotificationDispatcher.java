package notification;

import interfaces.NotificationService;
import model.Member;
import model.Notification;
import repo.LibraryDatabase;

import java.util.HashMap;
import java.util.Map;

/** Logs each message and passes it to the service registered for the member's channel. */
public class NotificationDispatcher implements NotificationService {
    private final LibraryDatabase db;
    private final Map<String, NotificationService> channels = new HashMap<>();

    public NotificationDispatcher(LibraryDatabase db) {
        this.db = db;
    }

    public void register(String channel, NotificationService service) {
        channels.put(channel, service);
    }

    @Override
    public void send(Member member, String message) {
        NotificationService service = channels.get(member.getChannel());
        if (service == null) {
            throw new IllegalArgumentException("No notification service for " + member.getChannel());
        }
        db.getNotifications().add(new Notification(member, message));
        service.send(member, message);
    }
}
