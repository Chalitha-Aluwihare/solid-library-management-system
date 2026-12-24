package model;

/** Stores a registered reader ID and notification preferences. */
public abstract class Member {
    private final String id;
    private final String name;
    private final String email;
    private final String phone;
    private final String channel;

    protected Member(String id, String name, String email, String phone, String channel) {
        this.id = requireText(id, "Member ID");
        this.name = requireText(name, "Name");
        this.email = requireText(email, "Email");
        this.phone = requireText(phone, "Phone");
        this.channel = requireText(channel, "Notification channel");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public abstract String getType();

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getChannel() {
        return channel;
    }

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
