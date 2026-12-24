package model;

/**
 * Library member model retaining the baseline fields from {@code before-solid/LibraryManager.java}.
 */
public class Member {
    private final String id;
    private final String name;
    private final String type;
    private final String email;
    private final String phone;
    private final String channel;

    public Member(String id, String name, String type, String email, String phone, String channel) {
        this.id = requireText(id, "Member ID");
        this.name = requireText(name, "Name");
        this.type = requireText(type, "Member type");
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

    public String getType() {
        return type;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getChannel() {
        return channel;
    }

    public boolean canBorrow() {
        return !type.equals("GUEST");
    }

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
