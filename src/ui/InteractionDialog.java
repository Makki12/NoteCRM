package ui;

import db.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Customer;
import model.Interaction;

import java.time.LocalDateTime;
import java.util.List;

public class InteractionDialog extends Stage {
    private final ListView<Interaction> interactionList = new ListView<>();
    private final ObservableList<Interaction> interactionData = FXCollections.observableArrayList();
    private final TextArea noteArea = new TextArea();
    private final DatabaseManager db = new DatabaseManager();

    public InteractionDialog(Customer customer) {
        setTitle("Görüşme Geçmişi - " + customer.getName());
        initModality(Modality.APPLICATION_MODAL);

        interactionList.setItems(interactionData);
        loadInteractions(customer.getId());

        Label label = new Label("Yeni Görüşme Notu:");
        noteArea.setPromptText("Görüşme notunu buraya yazın...");

        Button addBtn = new Button("Ekle");
        Button closeBtn = new Button("Kapat");

        addBtn.setOnAction(e -> {
            String note = noteArea.getText().trim();
            if (!note.isEmpty()) {
                Interaction newInteraction = new Interaction(0, customer.getId(), note, LocalDateTime.now());
                db.insertInteraction(newInteraction);
                noteArea.clear();
                loadInteractions(customer.getId());
            }
        });

        closeBtn.setOnAction(e -> close());

        HBox buttons = new HBox(10, addBtn, closeBtn);
        VBox entryBox = new VBox(8, label, noteArea, buttons);
        entryBox.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setTop(new Label("Görüşme Geçmişi"));
        root.setCenter(interactionList);
        root.setBottom(entryBox);

        Scene scene = new Scene(root, 450, 400);
        setScene(scene);
    }

    private void loadInteractions(int customerId) {
        List<Interaction> interactions = db.getInteractionsForCustomer(customerId);
        Customer customer = db.getCustomerById(customerId);
        if (customer != null && customer.getNotes() != null && !customer.getNotes().isBlank()) {
            LocalDateTime initialDate = customer.getReminderDate();
        if (initialDate == null) {
            initialDate = LocalDateTime.now().withSecond(0).withNano(0); // daha düzgün görünüm için
        }

        Interaction initialNote = new Interaction(
            -1, customerId,
            "[Müşteri oluşturulurken girilen not]: " + customer.getNotes(),
            initialDate
            );
            interactions.add(0, initialNote);
        }
        interactionData.setAll(interactions);
    }
}
