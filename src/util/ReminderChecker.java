package util;

import db.DatabaseManager;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import model.Customer;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class ReminderChecker {
    private final Timer timer = new Timer(true);
    private final DatabaseManager db = new DatabaseManager();

    public void start() {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                LocalDateTime now = LocalDateTime.now();

                List<Customer> all = db.getAllCustomers();

                for (Customer customer : all) {
                    LocalDateTime reminder = customer.getReminderDate();

                    if (reminder != null &&
                        now.isAfter(reminder.minusSeconds(10)) &&
                        now.isBefore(reminder.plusSeconds(30))) {

                        Platform.runLater(() -> {
                            Alert alert = new Alert(Alert.AlertType.INFORMATION);
                            alert.setTitle("Görüşme Hatırlatma");
                            alert.setHeaderText("Müşteri ile görüşme zamanı!");
                            alert.setContentText("Müşteri: " + customer.getName() +
                                    "\nFirma: " + customer.getCompany() +
                                    "\nDurum: " + customer.getStatus());
                            alert.show();
                        });

                        // Hatırlatma bir kez gösterildikten sonra sıfırla
                        customer.setReminderDate(null);
                        db.updateCustomer(customer);
                    }
                }
            }
        }, 0, 30_000); // her 30 saniyede bir çalışır
    }

    public void stop() {
        timer.cancel();
    }
}
