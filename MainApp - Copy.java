import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {
    private final AdoptionManager manager = new AdoptionManager();
    private final ObservableList<Pet> petRows = FXCollections.observableArrayList();
    private final ObservableList<Pet> deadRows = FXCollections.observableArrayList();
    private final ObservableList<AdoptionApplication> appRows = FXCollections.observableArrayList();

    private TableView<Pet> petTable;
    private ListView<Pet> petList;
    private TableView<AdoptionApplication> appTable;
    private TableView<Pet> deadTable;
    private Label deadSummaryLabel;

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab petsTab = new Tab("Pets", buildPetsPane());
        Tab appsTab = new Tab("Applications", buildAppsPane());
        Tab deadTab = new Tab("Dead", buildDeadPane());
        tabs.getTabs().addAll(petsTab, appsTab, deadTab);

        deadSummaryLabel = new Label("Dead Pets: 0");
        HBox bottomBar = new HBox(deadSummaryLabel);
        bottomBar.setPadding(new Insets(6, 12, 6, 12));

        BorderPane root = new BorderPane();
        root.setCenter(tabs);
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 820, 480);
        stage.setTitle("Pet Adoption System");
        stage.setScene(scene);
        stage.show();
    }

    private HBox buildPetsPane() {
        TextField idField = new TextField();
        idField.setPromptText("PET001");
        TextField nameField = new TextField();
        nameField.setPromptText("Max");
        ComboBox<String> speciesBox = new ComboBox<>();
        speciesBox.getItems().addAll("Dog", "Cat");
        speciesBox.setValue("Dog");

        Button addBtn = new Button("Add Pet");
        Button deadBtn = new Button("Dead");
        HBox btnBar = new HBox(8, addBtn, deadBtn);

        VBox form = new VBox(8,
                new Label("Pet ID"), idField,
                new Label("Name"), nameField,
                new Label("Species"), speciesBox,
                btnBar
        );
        form.setPadding(new Insets(12));
        form.setPrefWidth(220);

        petTable = new TableView<>(petRows);
        TableColumn<Pet, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Pet, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Pet, String> speciesCol = new TableColumn<>("Species");
        speciesCol.setCellValueFactory(new PropertyValueFactory<>("species"));
        TableColumn<Pet, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        petTable.getColumns().addAll(idCol, nameCol, speciesCol, statusCol);

        addBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            if (id.isEmpty() || name.isEmpty()) {
                warn("Please enter both Pet ID and Name.");
                return;
            }
            if (manager.findPetById(id) != null) {
                warn("Pet ID " + id + " already exists.");
                return;
            }
            Pet pet = "Cat".equals(speciesBox.getValue())
                    ? new Cat(id, name, 0)
                    : new Dog(id, name, 0);
            manager.addPet(pet);
            refreshAll();
            idField.clear();
            nameField.clear();
        });

        deadBtn.setOnAction(e -> {
            Pet selected = petTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                warn("Please select a pet from the table first.");
                return;
            }
            manager.getPets().remove(selected);
            manager.getApplications().removeIf(app -> selected.equals(app.getPet()));
            deadRows.add(selected);
            refreshAll();
        });

        HBox root = new HBox(10, form, petTable);
        HBox.setHgrow(petTable, Priority.ALWAYS);
        return root;
    }

    private VBox buildAppsPane() {
        petList = new ListView<>(petRows);
        petList.setPrefHeight(120);
        petList.setMinHeight(120);
        petList.setCellFactory(lv -> new ListCell<Pet>() {
            @Override
            protected void updateItem(Pet item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getId());
            }
        });

        TextField petIdField = new TextField();
        petIdField.setPromptText("Pet ID");
        TextField applicantField = new TextField();
        applicantField.setPromptText("Applicant Name");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        Button submitBtn = new Button("Submit Application");

        HBox submitBar = new HBox(8, petIdField, applicantField, phoneField, submitBtn);
        submitBar.setPadding(new Insets(8));

        appTable = new TableView<>(appRows);
        TableColumn<AdoptionApplication, Pet> petCol = new TableColumn<>("Pet ID");
        petCol.setCellValueFactory(new PropertyValueFactory<>("pet"));
        petCol.setCellFactory(col -> new TableCell<AdoptionApplication, Pet>() {
            @Override
            protected void updateItem(Pet item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getId());
            }
        });

        TableColumn<AdoptionApplication, String> applicantCol = new TableColumn<>("Applicant");
        applicantCol.setCellValueFactory(new PropertyValueFactory<>("applicant"));
        TableColumn<AdoptionApplication, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        TableColumn<AdoptionApplication, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        appTable.getColumns().addAll(petCol, applicantCol, phoneCol, statusCol);

        Button approveBtn = new Button("Approve");
        Button rejectBtn = new Button("Reject");
        HBox actionBar = new HBox(8, approveBtn, rejectBtn);
        actionBar.setPadding(new Insets(8));

        petList.getSelectionModel().selectedItemProperty().addListener((obs, oldPet, newPet) -> {
            if (newPet != null) {
                petIdField.setText(newPet.getId());
            }
        });

        submitBtn.setOnAction(e -> {
            String petId = petIdField.getText().trim();
            String applicant = applicantField.getText().trim();
            String phone = phoneField.getText().trim();
            if (petId.isEmpty() || applicant.isEmpty() || phone.isEmpty()) {
                warn("Please fill in Pet ID, Applicant Name and Phone.");
                return;
            }
            Pet target = manager.findPetById(petId);
            if (target == null) {
                warn("Pet ID " + petId + " was not found.");
                return;
            }
            try {
                manager.submitApplication(target, applicant, phone);
                refreshAll();
                petIdField.clear();
                applicantField.clear();
                phoneField.clear();
            } catch (Exception ex) {
                warn(ex.getMessage());
            }
        });

        approveBtn.setOnAction(e -> {
            AdoptionApplication selected = appTable.getSelectionModel().getSelectedItem();
            if (!checkPending(selected)) return;
            manager.approveApplication(selected);
            refreshAll();
        });

        rejectBtn.setOnAction(e -> {
            AdoptionApplication selected = appTable.getSelectionModel().getSelectedItem();
            if (!checkPending(selected)) return;
            manager.rejectApplication(selected);
            refreshAll();
        });

        VBox root = new VBox(6, new Label("All Pets"), petList, submitBar, appTable, actionBar);
        root.setPadding(new Insets(8));
        VBox.setVgrow(appTable, Priority.ALWAYS);
        return root;
    }

    private VBox buildDeadPane() {
        deadTable = new TableView<>(deadRows);
        TableColumn<Pet, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Pet, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Pet, String> speciesCol = new TableColumn<>("Species");
        speciesCol.setCellValueFactory(new PropertyValueFactory<>("species"));
        deadTable.getColumns().addAll(idCol, nameCol, speciesCol);

        VBox root = new VBox(8, new Label("Dead Pets"), deadTable);
        root.setPadding(new Insets(10));
        VBox.setVgrow(deadTable, Priority.ALWAYS);
        return root;
    }

    private void warn(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // Only a selected application that is still Pending can be approved or rejected
    private boolean checkPending(AdoptionApplication app) {
        if (app == null) {
            warn("Please select an application first.");
            return false;
        }
        if (!"Pending".equals(app.getStatus())) {
            warn("This application is already " + app.getStatus() + ".");
            return false;
        }
        return true;
    }

    private void refreshAll() {
        petRows.setAll(manager.getPets());
        appRows.setAll(manager.getApplications());
        deadSummaryLabel.setText("Dead Pets: " + deadRows.size());
        if (petTable != null) petTable.refresh();
        if (petList != null) petList.refresh();
        if (appTable != null) appTable.refresh();
        if (deadTable != null) deadTable.refresh();
    }

    public static void main(String[] args) {
        launch(args);
    }
}