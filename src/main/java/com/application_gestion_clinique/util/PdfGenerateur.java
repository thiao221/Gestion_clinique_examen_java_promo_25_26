package com.application_gestion_clinique.util;

import com.application_gestion_clinique.model.Consultation;
import com.application_gestion_clinique.model.Facture;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

public class PdfGenerateur {

    private static final Font TITRE    = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.WHITE);
    private static final Font SOUS_TITRE = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD, new BaseColor(30, 58, 95));
    private static final Font NORMAL   = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.DARK_GRAY);
    private static final Font BOLD     = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.BLACK);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ===== ORDONNANCE =====
    public static void genererOrdonnance(Consultation consultation) throws Exception {
        String nom = "ordonnance_" + consultation.getId() + ".pdf";
        Document doc = new Document(PageSize.A4, 50, 50, 60, 60);
        PdfWriter.getInstance(doc, new FileOutputStream(nom));
        doc.open();

        ajouterEntete(doc, "ORDONNANCE MÉDICALE");

        doc.add(new Paragraph(" "));
        ajouterInfo(doc, "Patient",  consultation.getPatient().getPrenom() + " " + consultation.getPatient().getNom());
        ajouterInfo(doc, "Âge",      consultation.getPatient().getAge() + " ans");
        ajouterInfo(doc, "Médecin",  "Dr. " + consultation.getMedecin().getNom() + " — " + consultation.getMedecin().getSpecialite());
        ajouterInfo(doc, "Date",     consultation.getDateConsultation().format(FMT));

        doc.add(new Paragraph(" "));
        ajouterSection(doc, "Diagnostic",    consultation.getDiagnostic());
        ajouterSection(doc, "Observations",  consultation.getObservations());
        ajouterSection(doc, "Prescription",  consultation.getPrescription());

        ajouterSignature(doc);
        doc.close();
    }

    // ===== FACTURE =====
    public static void genererFacture(Facture facture) throws Exception {
        String nom = "facture_" + facture.getNumeroFacture() + ".pdf";
        Document doc = new Document(PageSize.A4, 50, 50, 60, 60);
        PdfWriter.getInstance(doc, new FileOutputStream(nom));
        doc.open();

        ajouterEntete(doc, "FACTURE");

        doc.add(new Paragraph(" "));
        ajouterInfo(doc, "N° Facture", facture.getNumeroFacture());
        ajouterInfo(doc, "Date",       facture.getDateFacture().format(FMT));
        ajouterInfo(doc, "Patient",    facture.getConsultation().getPatient().getPrenom() + " " + facture.getConsultation().getPatient().getNom());
        ajouterInfo(doc, "Médecin",    "Dr. " + facture.getConsultation().getMedecin().getNom());

        doc.add(new Paragraph(" "));

        // Tableau montant
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);
        table.setHorizontalAlignment(Element.ALIGN_LEFT);
        ajouterLigneTable(table, "Consultation médicale", String.format("%.2f DA", facture.getMontantTotal()));
        ajouterLigneTable(table, "TOTAL", String.format("%.2f DA", facture.getMontantTotal()));
        doc.add(table);

        doc.add(new Paragraph(" "));
        ajouterInfo(doc, "Mode de paiement", facture.getModePaiement());
        ajouterInfo(doc, "Statut",           facture.getStatutPaiement().toString());

        doc.close();
    }

    // ===== Méthodes utilitaires =====
    private static void ajouterEntete(Document doc, String titre) throws Exception {
        PdfPTable header = new PdfPTable(1);
        header.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell(new Phrase("🏥  CLINIQUE MÉDICALE  —  " + titre, TITRE));
        cell.setBackgroundColor(new BaseColor(30, 58, 95));
        cell.setPadding(16);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(Rectangle.NO_BORDER);
        header.addCell(cell);
        doc.add(header);
    }

    private static void ajouterInfo(Document doc, String label, String valeur) throws Exception {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label + " : ", BOLD));
        p.add(new Chunk(valeur != null ? valeur : "—", NORMAL));
        p.setSpacingAfter(4);
        doc.add(p);
    }

    private static void ajouterSection(Document doc, String titre, String contenu) throws Exception {
        doc.add(new Paragraph(titre, SOUS_TITRE));
        Paragraph p = new Paragraph(contenu != null ? contenu : "—", NORMAL);
        p.setIndentationLeft(20);
        p.setSpacingAfter(10);
        doc.add(p);
    }

    private static void ajouterLigneTable(PdfPTable table, String label, String valeur) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, BOLD));
        PdfPCell c2 = new PdfPCell(new Phrase(valeur, NORMAL));
        c1.setPadding(8); c2.setPadding(8);
        table.addCell(c1); table.addCell(c2);
    }

    private static void ajouterSignature(Document doc) throws Exception {
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph(" "));
        Paragraph sig = new Paragraph("Signature du médecin :", BOLD);
        sig.setAlignment(Element.ALIGN_RIGHT);
        doc.add(sig);
    }
}