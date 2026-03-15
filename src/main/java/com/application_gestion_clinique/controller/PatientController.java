package com.application_gestion_clinique.controller;


import com.application_gestion_clinique.model.Patient;
import com.application_gestion_clinique.service.PatientService;
import com.application_gestion_clinique.util.NavigationUtil;
import com.application_gestion_clinique.util.SessionUtilisateur;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.beans.property.SimpleStringProperty;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class PatientController implements Initializable {

    @FXML private TableView<Patient> patientsTable;
    @FXML private TableColumn<Patient, String> idCol;
    @FXML private TableColumn<Patient, String> nomCol;
    @FXML private TableColumn<Patient, String> prenomCol;
    @FXML private TableColumn<Patient, String> ageCol;
    @FXML private TableColumn<Patient, String> sexeCol;
    @FXML private TableColumn<Patient, String> telCol;
    @FXML private TableColumn<Patient, String> sangCol;
    @FXML private TableColumn<Patient, Void>   actionsCol;
    @FXML private TextField searchField;

    private final PatientService patientService = new PatientService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerPatients();
    }

    private void configurerColonnes() {
        idCol.setCellValueFactory(c     -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        nomCol.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getNom()));
        prenomCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrenom()));
        ageCol.setCellValueFactory(c    -> new SimpleStringProperty(String.valueOf(c.getValue().getAge()) + " ans"));
        sexeCol.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getSexe()));
        telCol.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getTelephone()));
        sangCol.setCellValueFactory(c   -> new SimpleStringProperty(c.getValue().getGroupeSanguin()));

        // Colonne Actions avec boutons Modifier / Supprimer
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier  = new Button("✏️");
            private final Button btnSupprimer = new Button("🗑️");
            private final HBox box = new HBox(8, btnModifier, btnSupprimer);

            {
                btnModifier.setStyle("-fx-background-color:#3b82f6;-fx-text-fill:white;-fx-cursor:hand;");
                btnSupprimer.setStyle("-fx-background-color:#ef4444;-fx-text-fill:white;-fx-cursor:hand;");

                btnModifier.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    showFormulaire(p);
                });

                btnSupprimer.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    confirmerSuppression(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void chargerPatients() {
        List<Patient> patients = patientService.tousLesPatients();
        patientsTable.setItems(FXCollections.observableArrayList(patients));
    }

    @FXML
    public void handleSearch() {
        String terme = searchField.getText().trim();
        if (terme.isEmpty()) {
            chargerPatients();
        } else {
            patientsTable.setItems(
                    FXCollections.observableArrayList(patientService.rechercher(terme))
            );
        }
    }

    @FXML
    public void handleAjouter() {
        showFormulaire(null);
    }

    private void showFormulaire(Patient patientExistant) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle(patientExistant == null ? "Nouveau Patient" : "Modifier Patient");

        // Champs
        TextField nomF        = new TextField();
        TextField prenomF     = new TextField();
        DatePicker dateF      = new DatePicker();
        ComboBox<String> sexeF = new ComboBox<>();
        TextField telF        = new TextField();
        TextField adresseF    = new TextField();
        ComboBox<String> sangF = new ComboBox<>();
        TextArea antecedentsF = new TextArea();
        antecedentsF.setPrefRowCount(3);

        sexeF.getItems().addAll("M", "F");
        sangF.getItems().addAll("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

        // Pré-remplir si modification
        if (patientExistant != null) {
            nomF.setText(patientExistant.getNom());
            prenomF.setText(patientExistant.getPrenom());
            dateF.setValue(patientExistant.getDateNaissance());
            sexeF.setValue(patientExistant.getSexe());
            telF.setText(patientExistant.getTelephone());
            adresseF.setText(patientExistant.getAdresse());
            sangF.setValue(patientExistant.getGroupeSanguin());
            antecedentsF.setText(patientExistant.getAntecedentsMedicaux());
        }

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.addRow(0, new Label("Nom *"),         nomF);
        grid.addRow(1, new Label("Prénom *"),      prenomF);
        grid.addRow(2, new Label("Date naissance"), dateF);
        grid.addRow(3, new Label("Sexe"),           sexeF);
        grid.addRow(4, new Label("Téléphone"),      telF);
        grid.addRow(5, new Label("Adresse"),        adresseF);
        grid.addRow(6, new Label("Groupe sanguin"), sangF);
        grid.addRow(7, new Label("Antécédents"),    antecedentsF);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Patient p = (patientExistant != null) ? patientExistant : new Patient();
                p.setNom(nomF.getText().trim());
                p.setPrenom(prenomF.getText().trim());
                p.setDateNaissance(dateF.getValue() != null ? dateF.getValue() : LocalDate.now());
                p.setSexe(sexeF.getValue());
                p.setTelephone(telF.getText().trim());
                p.setAdresse(adresseF.getText().trim());
                p.setGroupeSanguin(sangF.getValue());
                p.setAntecedentsMedicaux(antecedentsF.getText().trim());
                return p;
            }
            return null;
        });

        Optional<Patient> result = dialog.showAndWait();
        result.ifPresent(p -> {
            try {
                if (patientExistant == null) patientService.ajouter(p);
                else patientService.modifier(p);
                chargerPatients();
            } catch (Exception e) {
                showAlert("Erreur", e.getMessage());
            }
        });
    }

    private void confirmerSuppression(Patient patient) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer " + patient.getPrenom() + " " + patient.getNom() + " ?",
                ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmation");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                patientService.supprimer(patient.getId());
                chargerPatients();
            }
        });
    }

    private void showAlert(String titre, String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    // Navigation
    @FXML void showDashboard(ActionEvent e)    { try { NavigationUtil.naviguer(e, "dashboard.fxml");  } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showRendezVous(ActionEvent e)   { try { NavigationUtil.naviguer(e, "rendezVous.fxml"); } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showConsultations(ActionEvent e){ try { NavigationUtil.naviguer(e, "consultation.fxml"); } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showFactures(ActionEvent e)     { try { NavigationUtil.naviguer(e, "facture.fxml");    } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void handleLogout(ActionEvent e)     { SessionUtilisateur.fermerSession(); try { NavigationUtil.naviguer(e, "login.fxml"); } catch (Exception ex) { ex.printStackTrace(); } }
}
