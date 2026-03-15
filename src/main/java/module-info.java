module com.application_gestion_clinique {
    // JavaFX
    requires javafx.controls;
    requires javafx.fxml;

    // JPA / Hibernate
    requires jakarta.persistence;
    requires org.hibernate.orm.core;

    // BCrypt
    requires jbcrypt;
    requires static lombok;
    requires itextpdf;

    // Ouvre les packages à Hibernate pour qu'il puisse lire tes entités
    opens com.application_gestion_clinique.model to org.hibernate.orm.core, javafx.base;
    opens com.application_gestion_clinique.controller to javafx.fxml;

    // Exports
    exports com.application_gestion_clinique;
}