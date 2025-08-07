package model;

import java.time.LocalDateTime;

public class Interaction {
    private int id;
    private int customerId;
    private String note;
    private LocalDateTime date;

    public Interaction(int id, int customerId, String note, LocalDateTime date) {
        this.id = id;
        this.customerId = customerId;
        this.note = note;
        this.date = date;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public String getNote() { return note; }
    public LocalDateTime getDate() { return date; }

    public void setNote(String note) { this.note = note; }
    public void setDate(LocalDateTime date) { this.date = date; }

    @Override
    public String toString() {
        return date.toString() + " - " + note;
    }
}
