package ui;

import java.time.LocalDateTime;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Customer;
import util.Validator;

public class CustomerForm extends Stage {
    private boolean saved = false;

    private final TextField nameField = new TextField();
    private final TextField companyField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField emailField = new TextField();
    private final ComboBox<String> statusBox = new ComboBox<>();
    private final TextArea notesArea = new TextArea();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<Integer> hourBox = new ComboBox<>();
    private final ComboBox<Integer> minuteBox = new ComboBox<>();

    private final Customer customer;

    public CustomerForm(Customer customer) {
        this.customer = customer != null ? customer : new Customer();

        setTitle(customer != null ? "Müşteri Düzenle" : "Yeni Müşteri");
        initModality(Modality.APPLICATION_MODAL);

        statusBox.getItems().addAll("İlk Görüşme", "Teklif Verildi", "Satış Yapıldı", "İptal");
        statusBox.setValue(this.customer.getStatus());

        for (int i = 0; i < 24; i++) hourBox.getItems().add(i);
        for (int i = 0; i < 60; i++) minuteBox.getItems().add(i);

        // Eski verileri doldur
        nameField.setText(this.customer.getName());
        companyField.setText(this.customer.getCompany());
        phoneField.setText(this.customer.getPhone());
        emailField.setText(this.customer.getEmail());
        notesArea.setText(this.customer.getNotes());

        if (this.customer.getReminderDate() != null) {
            datePicker.setValue(this.customer.getReminderDate().toLocalDate());
            hourBox.setValue(this.customer.getReminderDate().getHour());
            minuteBox.setValue(this.customer.getReminderDate().getMinute());
        }

        GridPane grid = new GridPane();
        grid.setVgap(8);
        grid.setHgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Ad Soyad:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Firma:"), 0, 1);
        grid.add(companyField, 1, 1);

        grid.add(new Label("Telefon:"), 0, 2);
        grid.add(phoneField, 1, 2);

        grid.add(new Label("E-posta:"), 0, 3);
        grid.add(emailField, 1, 3);

        grid.add(new Label("Durum:"), 0, 4);
        grid.add(statusBox, 1, 4);

        grid.add(new Label("Notlar:"), 0, 5);
        grid.add(notesArea, 1, 5);

        grid.add(new Label("Hatırlatma Tarihi:"), 0, 6);
        grid.add(datePicker, 1, 6);

        grid.add(new Label("Saat:"), 0, 7);
        HBox timeBox = new HBox(5, hourBox, new Label(":"), minuteBox);
        grid.add(timeBox, 1, 7);

        Button saveBtn = new Button("Kaydet");
        Button cancelBtn = new Button("İptal");

        saveBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (!Validator.isNotEmpty(name)) {
                showError("Ad Soyad boş bırakılamaz.");
                return;
            }

            if (!Validator.isValidPhone(phone)) {
                showError("Telefon sadece rakamlardan oluşmalıdır.");
                return;
            }

            if (!Validator.isValidEmail(email)) {
                showError("Geçerli bir e-posta adresi giriniz.");
                return;
            }

            saved = true;
            close();
        });

        cancelBtn.setOnAction(e -> {
            saved = false;
            close();
        });

        grid.add(saveBtn, 0, 8);
        grid.add(cancelBtn, 1, 8);

        setScene(new Scene(grid));
    }

    public boolean isSaved() {
        return saved;
    }

    public Customer getCustomerData() {
        if (datePicker.getValue() != null && hourBox.getValue() != null && minuteBox.getValue() != null) {
            LocalDateTime dateTime = datePicker.getValue().atTime(hourBox.getValue(), minuteBox.getValue());
            customer.setReminderDate(dateTime);
        } else {
            customer.setReminderDate(null);
        }

        customer.setName(nameField.getText().trim());
        customer.setCompany(companyField.getText().trim());
        customer.setPhone(phoneField.getText().trim());
        customer.setEmail(emailField.getText().trim());
        customer.setStatus(statusBox.getValue());
        customer.setNotes(notesArea.getText().trim());
        return customer;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Geçersiz Giriş");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
