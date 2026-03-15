package com.application_gestion_clinique.controller;

import com.application_gestion_clinique.model.Consultation;
import com.application_gestion_clinique.model.Facture;
import com.application_gestion_clinique.model.enums.StatutPaiement;
import com.application_gestion_clinique.service.ConsultationService;
import com.application_gestion_clinique.service.FactureService;
import com.application_gestion_clinique.util.NavigationUtil;
import com.application_gestion_clinique.util.PdfGenerateur;
import com.application_gestion_clinique.util.SessionUtilisateur;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class FactureController implements Initializable {

    @FXML private TableView<Facture> factureTable;
    @FXML private TableColumn<Facture, String> numeroCol;
    @FXML private TableColumn<Facture, String> dateCol;
    @FXML private TableColumn<Facture, String> patientCol;
    @FXML private TableColumn<Facture, String> montantCol;
    @FXML private TableColumn<Facture, String> modeCol;
    @FXML private TableColumn<Facture, String> statutCol;
    @FXML private TableColumn<Facture, Void>   actionsCol;

    private final FactureService factureService       = new FactureService();
    private final ConsultationService consultService  = new ConsultationService();
    private final DateTimeFormatter fmt               = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerFactures();
    }

    private void configurerColonnes() {
        numeroCol.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getNumeroFacture()));
        dateCol.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getDateFacture().format(fmt)));
        patientCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getConsultation().getPatient().getPrenom() + " " +
                        c.getValue().getConsultation().getPatient().getNom()));
        montantCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f DA", c.getValue().getMontantTotal())));
        modeCol.setCellValueFactory(c    -> new SimpleStringProperty(c.getValue().getModePaiement()));
        statutCol.setCellValueFactory(c  -> new SimpleStringProperty(c.getValue().getStatutPaiement().toString()));

        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button btnPayer = new Button("✅ Payer");
            private final Button btnPdf   = new Button("📄 PDF");
            private final HBox box = new HBox(8, btnPayer, btnPdf);
            {
                btnPayer.setStyle("-fx-background-color:#10b981;-fx-text-fill:white;-fx-cursor:hand;");
                btnPdf.setStyle("-fx-background-color:#3b82f6;-fx-text-fill:white;-fx-cursor:hand;");

                btnPayer.setOnAction(e -> {
                    Facture f = getTableView().getItems().get(getIndex());
                    factureService.marquerPayee(f.getId());
                    chargerFactures();
                });
                btnPdf.setOnAction(e -> {
                    Facture f = getTableView().getItems().get(getIndex());
                    try {
                        PdfGenerateur.genererFacture(f);
                        new Alert(Alert.AlertType.INFORMATION, "Facture PDF générée !", ButtonType.OK).showAndWait();
                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, "Erreur PDF : " + ex.getMessage(), ButtonType.OK).showAndWait();
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Facture f = getTableView().getItems().get(getIndex());
                btnPayer.setVisible(f.getStatutPaiement() == StatutPaiement.NON_PAYE);
                setGraphic(box);
            }
        });
    }

    private void chargerFactures() {
        factureTable.setItems(FXCollections.observableArrayList(factureService.historique()));
    }

    @FXML
    public void handleAjouter() {
        List<Consultation> consultations = consultService.toutesLesConsultations();

        Dialog<Facture> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle Facture");

        ComboBox<Consultation> consultBox = new ComboBox<>(FXCollections.observableArrayList(consultations));
        consultBox.setPromptText("Choisir une consultation");
        consultBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Consultation c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? null :
                        c.getPatient().getPrenom() + " " + c.getPatient().getNom()
                                + " — " + c.getDateConsultation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        });
        consultBox.setButtonCell(consultBox.getCellFactory().call(null));

        TextField montantField = new TextField(); montantField.setPromptText("Montant en DA");
        ComboBox<String> modeBox = new ComboBox<>();
        modeBox.getItems().addAll("ESPECES", "CARTE_BANCAIRE", "VIREMENT", "ASSURANCE");
        modeBox.setPromptText("Mode de paiement");

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.addRow(0, new Label("Consultation *"), consultBox);
        grid.addRow(1, new Label("Montant (DA) *"), montantField);
        grid.addRow(2, new Label("Mode paiement"), modeBox);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && consultBox.getValue() != null && !montantField.getText().isEmpty()) {
                try {
                    double montant = Double.parseDouble(montantField.getText().trim());
                    return factureService.generer(consultBox.getValue(), montant, modeBox.getValue());
                } catch (NumberFormatException e) {
                    new Alert(Alert.AlertType.ERROR, "Montant invalide.", ButtonType.OK).showAndWait();
                }
            }
            return null;
        });

        dialog.showAndWait();
        chargerFactures();
    }

    // Navigation
    @FXML void showDashboard(ActionEvent e)    { try { NavigationUtil.naviguer(e, "dashboard.fxml");    } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showPatients(ActionEvent e)     { try { NavigationUtil.naviguer(e, "patients.fxml");     } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showRendezVous(ActionEvent e)   { try { NavigationUtil.naviguer(e, "rendezVous.fxml");   } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void showConsultations(ActionEvent e){ try { NavigationUtil.naviguer(e, "consultation.fxml"); } catch (Exception ex) { ex.printStackTrace(); } }
    @FXML void handleLogout(ActionEvent e)     { SessionUtilisateur.fermerSession(); try { NavigationUtil.naviguer(e, "login.fxml"); } catch (Exception ex) { ex.printStackTrace(); } }
}