package ui;

import db.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import model.Customer;
import util.PdfExporter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class MainView {
    private final BorderPane root;
    private final TableView<Customer> tableView;
    private final ObservableList<Customer> customerList;
    DatabaseManager db = new DatabaseManager();
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilterBox = new ComboBox<>();


    public MainView() {
        root = new BorderPane();
        tableView = new TableView<>();
        customerList = FXCollections.observableArrayList();

        setupTable();

        searchField.setPromptText("Ara...");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> loadCustomers());

        statusFilterBox.getItems().addAll("Tüm Durumlar", "İlk Görüşme", "Teklif Verildi", "Satış Yapıldı", "İptal");
        statusFilterBox.setValue("Tüm Durumlar");
        statusFilterBox.setOnAction(e -> loadCustomers());


        Label title = new Label("Müşteri Listesi");
        title.setStyle("-fx-font-size: 18px; -fx-padding: 10 0 10 10;");

        Button addButton = new Button("Yeni Müşteri");
        Button deleteButton = new Button("Sil");
        Button editButton = new Button("Düzenle");
        Button exportButton = new Button("Dışa Aktar (CSV)");
        Button interactionsButton = new Button("Görüşmeler");
        Button exportBtn = new Button("PDF Dışa Aktar");

        HBox topBar = new HBox(10, title, addButton, deleteButton, editButton, interactionsButton, exportBtn,exportButton, statusFilterBox, searchField);
        topBar.setPadding(new Insets(10));
        //topBar ekstra sildin.

        root.setTop(topBar);
        root.setCenter(tableView);

        exportBtn.setOnAction(e -> {
            List<Customer> all = customerList;
            String filePath = "musteriler.pdf";
            PdfExporter.exportCustomerList(all, filePath);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("PDF Oluşturuldu");
            alert.setHeaderText(null);
            alert.setContentText("PDF başarıyla oluşturuldu:\n" + filePath);
            alert.showAndWait();
        });

        addButton.setOnAction(e -> {
            CustomerForm form = new CustomerForm(null); // yeni müşteri
            form.showAndWait();

            if (form.isSaved()) {
                Customer newCustomer = form.getCustomerData();
                db.insertCustomer(newCustomer);
                loadCustomers(); // tabloyu yenile
            }
        });

        deleteButton.setOnAction(e -> {
            Customer selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Silme Onayı");
                confirm.setHeaderText("Seçili müşteri silinecek");
                confirm.setContentText(selected.getName() + " adlı müşteri silinsin mi?");
                
                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        db.deleteCustomer(selected.getId());
                        loadCustomers();
                    }
                });
            } else {
                Alert warn = new Alert(Alert.AlertType.WARNING);
                warn.setTitle("Seçim Yok");
                warn.setHeaderText(null);
                warn.setContentText("Lütfen silmek için bir müşteri seçin.");
                warn.showAndWait();
            }
        });

        exportButton.setOnAction(e -> {
        try {
            File file = new File("customers.csv");
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("Ad Soyad,Firma,Telefon,E-Posta,Durum,Notlar");

                for (Customer c : customerList) {
                    String line = String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                            c.getName(),
                            c.getCompany(),
                            c.getPhone(),
                            c.getEmail(),
                            c.getStatus(),
                            c.getNotes().replace("\n", " ").replace("\"", "'")); // notlar düzgün çıksın diye

                    writer.println(line);
                }
            }

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Dışa Aktarma Başarılı");
                success.setHeaderText(null);
                success.setContentText("customers.csv başarıyla oluşturuldu.");
                success.showAndWait();

            } catch (IOException ex) {
                ex.printStackTrace();
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Hata");
                error.setHeaderText("CSV dışa aktarma başarısız oldu.");
                error.setContentText(ex.getMessage());
                error.showAndWait();
            }
        });

        editButton.setOnAction(e -> {
            Customer selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                CustomerForm form = new CustomerForm(selected);
                form.showAndWait();

                if (form.isSaved()) {
                    Customer updated = form.getCustomerData();
                    db.updateCustomer(updated);
                    loadCustomers();
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Seçim Yok");
                alert.setHeaderText(null);
                alert.setContentText("Lütfen düzenlemek için bir müşteri seçin.");
                alert.showAndWait();
            }
        });
        loadCustomers();
        
        interactionsButton.setOnAction(e -> {
            Customer selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                InteractionDialog dialog = new InteractionDialog(selected);
                dialog.showAndWait();
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Seçim Yok");
                alert.setHeaderText(null);
                alert.setContentText("Lütfen bir müşteri seçin.");
                alert.showAndWait();
            }
        });
    }

    private void setupTable() {
        TableColumn<Customer, String> nameCol = new TableColumn<>("Ad Soyad");
        nameCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));

        TableColumn<Customer, String> companyCol = new TableColumn<>("Firma");
        companyCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCompany()));

        TableColumn<Customer, String> phoneCol = new TableColumn<>("Telefon");
        phoneCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getPhone()));

        TableColumn<Customer, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getStatus()));
        tableView.getColumns().addAll(nameCol, companyCol, phoneCol, statusCol);
        tableView.setItems(customerList);

        tableView.setRowFactory(tv -> {
            TableRow<Customer> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Customer selected = row.getItem();
                    InteractionDialog dialog = new InteractionDialog(selected);
                    dialog.showAndWait();
                }
            });
            return row;
        });
    }

    private void loadCustomers() {
        DatabaseManager db = new DatabaseManager();
        List<Customer> all = db.getAllCustomers();

        String search = searchField.getText().toLowerCase();
        String status = statusFilterBox.getValue();

        List<Customer> filtered = all.stream()
            .filter(c -> {
                boolean matchesSearch = search.isBlank() ||
                        (c.getName() != null && c.getName().toLowerCase().contains(search)) ||
                        (c.getCompany() != null && c.getCompany().toLowerCase().contains(search)) ||
                        (c.getPhone() != null && c.getPhone().toLowerCase().contains(search));

                boolean matchesStatus = "Tüm Durumlar".equals(status) ||
                        (status != null && status.equals(c.getStatus()));

                return matchesSearch && matchesStatus;
            })
            .toList();

        customerList.setAll(filtered);
        tableView.getSelectionModel().clearSelection();
    }


    public BorderPane getRoot() {
        return root;
    }
}
