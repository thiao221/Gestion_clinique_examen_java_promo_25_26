package com.application_gestion_clinique;

import com.application_gestion_clinique.config.JpaConfig;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Force Hibernate à se connecter et créer les tables au démarrage
        JpaConfig.getEntityManagerFactory();
        System.out.println("Base de données initialisée !");

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/application_gestion_clinique/fxml/login.fxml")
        );
        Scene scene = new Scene(loader.load(), 900, 600);
        String css = getClass().getResource("/com/application_gestion_clinique/css/style.css").toExternalForm();
        scene.getStylesheets().add(css);
        stage.setTitle("Clinique Médicale");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}