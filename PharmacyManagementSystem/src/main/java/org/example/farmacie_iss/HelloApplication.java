package org.example.farmacie_iss;

import domain.*;
import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import repository.*;
import service.*;

import java.time.format.DateTimeFormatter;

public class HelloApplication extends Application {

    private PersonalMedicalDBRepository personalRepo;
    private MedicamentDBRepository medicamentRepo;
    private ComandaDBRepository comandaRepo;
    private FarmacistDBRepository farmacistRepo;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            personalRepo = new PersonalMedicalDBRepository();
            medicamentRepo = new MedicamentDBRepository();
            comandaRepo = new ComandaDBRepository();
            farmacistRepo = new FarmacistDBRepository();
        } catch (Exception e) {
            e.printStackTrace();
        }

        primaryStage.setTitle("Farmacie Spital");

        Button btnFarmacist = new Button("Farmacist");
        Button btnPersonalMedical = new Button("Personal Medical");

        btnFarmacist.setStyle("-fx-font-size: 16px; -fx-padding: 15px; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnPersonalMedical.setStyle("-fx-font-size: 16px; -fx-padding: 15px; -fx-background-color: #2196F3; -fx-text-fill: white;");

        btnFarmacist.setOnAction(e -> openFarmacistPage());
        btnPersonalMedical.setOnAction(e -> openPersonalMedicalPage());

        VBox mainLayout = new VBox(20, btnFarmacist, btnPersonalMedical);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setStyle("-fx-background-color: #f0f8ff; -fx-padding: 30px;");

        Scene mainScene = new Scene(mainLayout, 600, 400);
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    private void openFarmacistPage() {
        Stage stage = new Stage();
        stage.setTitle("Pagina Farmacist");

        TableView<Comanda> comenziTable = new TableView<>();
        comenziTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        var comenziNeonorate = new ComandaService(comandaRepo).getComenziNeonorate();
        comenziTable.getItems().addAll(comenziNeonorate);

        TableColumn<Comanda, String> idCol = new TableColumn<>("ID comanda");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(comenziTable.getItems().indexOf(data.getValue()) + 1)
        ));

        TableColumn<Comanda, String> numeMedCol = new TableColumn<>("Medicament");
        numeMedCol.setCellValueFactory(data -> {
            Medicament med = new MedicamentService(medicamentRepo).cautaDupaId(data.getValue().getIdMedicament());
            return new SimpleStringProperty(med != null ? med.getDenumire() : "N/A");
        });

        TableColumn<Comanda, Integer> cantitateCol = new TableColumn<>("Cantitate");
        cantitateCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantitate()).asObject());

        TableColumn<Comanda, String> sectieCol = new TableColumn<>("Secție");
        sectieCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSectie()));

        TableColumn<Comanda, String> dataCol = new TableColumn<>("Data și Ora");
        dataCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getDataOra().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));

        comenziTable.getColumns().addAll(idCol, numeMedCol, cantitateCol, sectieCol, dataCol);

        Button btnOnoreaza = new Button("Onorează Comanda");
        btnOnoreaza.setStyle("-fx-font-size: 14px; -fx-padding: 10px; -fx-background-color: #4CAF50; -fx-text-fill: white;");

        btnOnoreaza.setOnAction(e -> {
            Comanda selected = comenziTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                new ComandaService(comandaRepo).onoreazaComanda(selected.getIdComanda());
                comenziTable.getItems().remove(selected);
                showAlert("Comanda onorată cu succes!");
                comenziTable.refresh();
            }
        });

        VBox layout = new VBox(20, comenziTable, btnOnoreaza);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #ffffff; -fx-padding: 20px;");

        stage.setScene(new Scene(layout, 800, 500));
        stage.show();
    }

    private void openPersonalMedicalPage() {
        Stage stage = new Stage();
        stage.setTitle("Autentificare Personal Medical");

        TextField nameField = new TextField();
        nameField.setPromptText("Nume");

        TextField sectionField = new TextField();
        sectionField.setPromptText("Secție");

        Button loginButton = new Button("Autentificare");
        loginButton.setStyle("-fx-font-size: 14px; -fx-padding: 10px; -fx-background-color: #2196F3; -fx-text-fill: white;");

        loginButton.setOnAction(e -> {
            String name = nameField.getText();
            String section = sectionField.getText();

            if (name.isEmpty() || section.isEmpty()) {
                showError("Eroare", "Introduceți toate datele!");
                return;
            }

            PersonalMedical personal = new PersonalMedicalService(personalRepo)
                    .getTotPersonalul().stream()
                    .filter(p -> p.getNume().equals(name) && p.getSectie().equals(section))
                    .findFirst()
                    .orElse(null);

            if (personal != null) {
                openComenziPage(personal);
                stage.close();
            } else {
                showError("Eroare", "Date incorecte!");
            }
        });

        VBox layout = new VBox(10, nameField, sectionField, loginButton);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #f0f8ff; -fx-padding: 30px;");

        stage.setScene(new Scene(layout, 400, 300));
        stage.show();
    }

    private void openComenziPage(PersonalMedical personal) {
        Stage stage = new Stage();
        stage.setTitle("Pagina Comenzi Personal Medical");

        MedicamentService medicamentService = new MedicamentService(medicamentRepo);
        ComandaService comandaService = new ComandaService(comandaRepo);

        TableView<Medicament> medicamenteTable = new TableView<>();
        medicamenteTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        medicamenteTable.getItems().addAll(medicamentService.getToate());

        TableColumn<Medicament, Integer> idMed = new TableColumn<>("ID medicament");
        idMed.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getId()).asObject());

        TableColumn<Medicament, String> numeMed = new TableColumn<>("Denumire");
        numeMed.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDenumire()));

        TableColumn<Medicament, Integer> cantMed = new TableColumn<>("Cantitate");
        cantMed.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantitate()).asObject());

        medicamenteTable.getColumns().addAll(idMed, numeMed, cantMed);

        TableView<Comanda> comenziTable = new TableView<>();
        comenziTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        var comenziSectie = comandaService.getComenziNeonoratePeSectie(personal.getSectie());
        comenziTable.getItems().addAll(comenziSectie);

        TableColumn<Comanda, String> idCom = new TableColumn<>("ID comanda");
        idCom.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(
                comenziSectie.indexOf(data.getValue()) + 1)));

        TableColumn<Comanda, String> numeMedCom = new TableColumn<>("Medicament");
        numeMedCom.setCellValueFactory(data -> {
            Medicament med = medicamentService.cautaDupaId(data.getValue().getIdMedicament());
            return new SimpleStringProperty(med != null ? med.getDenumire() : "?");
        });

        TableColumn<Comanda, Integer> cantCom = new TableColumn<>("Cantitate");
        cantCom.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantitate()).asObject());

        comenziTable.getColumns().addAll(idCom, numeMedCom, cantCom);

        TextField idField = new TextField();
        idField.setPromptText("ID Medicament");

        TextField cantitateField = new TextField();
        cantitateField.setPromptText("Cantitate");

        Button btnPlaseaza = new Button("Plasează Comanda");
        btnPlaseaza.setStyle("-fx-font-size: 14px; -fx-padding: 10px; -fx-background-color: #2196F3; -fx-text-fill: white;");

        btnPlaseaza.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                int cant = Integer.parseInt(cantitateField.getText());
                Medicament med = medicamentService.cautaDupaId(id);

                if (med != null && med.getCantitate() >= cant) {
                    medicamentService.actualizeazaStoc(med, cant);

                    Comanda comanda = new Comanda(id, cant, personal.getSectie());
                    comandaService.adaugaComanda(comanda, personal.getSectie());

                    showAlert("Comanda a fost plasată cu succes!");

                    comenziTable.getItems().setAll(comandaService.getComenziNeonoratePeSectie(personal.getSectie()));
                    medicamenteTable.getItems().setAll(medicamentService.getToate());

                    idField.clear();
                    cantitateField.clear();
                } else {
                    showError("Eroare", "Cantitate insuficientă sau medicament inexistent.");
                }
            } catch (Exception ex) {
                showError("Eroare", "Date invalide.");
            }
        });

        VBox layout = new VBox(15, medicamenteTable, comenziTable, idField, cantitateField, btnPlaseaza);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #ffffff; -fx-padding: 20px;");

        stage.setScene(new Scene(layout, 900, 600));
        stage.show();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succes");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
