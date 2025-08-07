package model;

import java.time.LocalDateTime;

public class Customer {
    private int id;
    private String name;
    private String company;
    private String phone;
    private String email;
    private String status;
    private String notes;
    private LocalDateTime reminderDate;

    public Customer(int id, String name, String company, String phone, String email, String status, String notes) {
        this.id = id;
        this.name = name;
        this.company = company;
        this.phone = phone;
        this.email = email;
        this.status = status;
        this.notes = notes;
    }

    public Customer() {
        this(-1, "", "", "", "", "İlk Görüşme", "");
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getReminderDate() { return reminderDate; }
    public void setReminderDate(LocalDateTime reminderDate) { this.reminderDate = reminderDate; }

    @Override
    public String toString() {
        return name + " - " + company;
    }
}
