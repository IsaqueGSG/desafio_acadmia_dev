package model;

public class SupportTicket {
    private String title;
    private String message;
    private User user;

    public SupportTicket(
            String title,
            String message,
            User user) {

        this.title = title;
        this.message = message;
        this.user = user;
    }

    public String getTitle() {
        return this.title;
    }

    public String getMessage() {
        return this.message;
    }

    public User getUser() {
        return this.user;
    }

}