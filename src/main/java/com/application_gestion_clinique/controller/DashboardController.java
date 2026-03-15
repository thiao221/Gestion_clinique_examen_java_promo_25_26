package com.application_gestion_clinique.controller;

import com.application_gestion_clinique.model.RendezVous;
import com.application_gestion_clinique.service.ConsultationService;
import com.application_gestion_clinique.service.FactureService;
import com.application_gestion_clinique.service.PatientService;
import com.application_gestion_clinique.service.RendezVousService;
import com.application_gestion_clinique.model.enums.StatutPaiement;
import com.application_gestion_clinique.util.NavigationUtil;
import com.application_gestion_clinique.util.SessionUtilisateur;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label userLabel;
    @FXML private Label nbPatientsLabel;
    @FXML private Label nbRdvLabel;
    @FXML private Label nbConsultLabel;
    @FXML private Label nbFacturesLabel;

    @FXML private TableView<RendezVous> rdvTable;
    @FXML private TableColumn<RendezVous, String> rdvHeureCol;
    @FXML private TableColumn<RendezVous, String> rdvPatientCol;
    @FXML private TableColumn<RendezVous, String> rdvMedecinCol;
    @FXML private TableColumn<RendezVous, String> rdvMotifCol;
    @FXML private TableColumn<RendezVous, String> rdvStatutCol;

    private final PatientService patientService         = new PatientService();
    private final RendezVousService rendezVousService   = new RendezVousService();
    private final ConsultationService consultService    = new ConsultationService();
    private final FactureService factureService         = new FactureService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Affiche le nom de l'utilisateur connecté
        if (SessionUtilisateur.getUtilisateurCourant() != null) {
            userLabel.setText("👤 " + SessionUtilisateur.getUtilisateurCourant().getPrenom()
                    + " " + SessionUtilisateur.getUtilisateurCourant().getNom());
        }

        // Stats
        nbPatientsLabel.setText(String.valueOf(patientService.tousLesPatients().size()));
        nbRdvLabel.setText(String.valueOf(rendezVousService.rdvDuJour().size()));
        nbConsultLabel.setText(String.valueOf(consultService.toutesLesConsultations().size()));

        long impayees = factureService.historique().stream()
                .filter(f -> f.getStatutPaiement() == StatutPaiement.NON_PAYE)
                .count();
        nbFacturesLabel.setText(String.valueOf(impayees));

        // Table RDV du jour
        chargerRdvDuJour();
    }

    private void chargerRdvDuJour() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        List<RendezVous> rdvs = rendezVousService.rdvDuJour();

        rdvHeureCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getDateHeure().format(fmt)));
        rdvPatientCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getPatient().getPrenom() + " " + c.getValue().getPatient().getNom()));
        rdvMedecinCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        "Dr. " + c.getValue().getMedecin().getNom()));
        rdvMotifCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getMotif()));
        rdvStatutCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getStatut().toString()));

        rdvTable.setItems(FXCollections.observableArrayList(rdvs));
    }

    // Navigation sidebar
    @FXML void showDashboard(ActionEvent e) { /* déjà là */ }

    @FXML void showPatients(ActionEvent e) {
        try { NavigationUtil.naviguer(e, "patients.fxml"); }
        catch (Exception ex) { ex.printStackTrace(); }
    }

    @FXML void showRendezVous(ActionEvent e) {
        try { NavigationUtil.naviguer(e, "rendezVous.fxml"); }
        catch (Exception ex) { ex.printStackTrace(); }
    }

    @FXML void showConsultations(ActionEvent e) {
        try { NavigationUtil.naviguer(e, "consultation.fxml"); }
        catch (Exception ex) { ex.printStackTrace(); }
    }

    @FXML void showFactures(ActionEvent e) {
        try { NavigationUtil.naviguer(e, "facture.fxml"); }
        catch (Exception ex) { ex.printStackTrace(); }
    }

    @FXML void handleLogout(ActionEvent e) {
        SessionUtilisateur.fermerSession();
        try { NavigationUtil.naviguer(e, "login.fxml"); }
        catch (Exception ex) { ex.printStackTrace(); }
    }
}