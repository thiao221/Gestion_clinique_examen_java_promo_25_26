package com.application_gestion_clinique.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;

public class NavigationUtil {

    public static void naviguer(ActionEvent event, String fxmlPath) throws Exception {

        // charge le fichier FXML
        FXMLLoader loader = new FXMLLoader(
                NavigationUtil.class.getResource("/com/application_gestion_clinique/fxml/" + fxmlPath)
        );

        //cree la nouvelle Scene
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(
                NavigationUtil.class.getResource("/com/application_gestion_clinique/css/style.css").toExternalForm()
        );

        //chargement de la Scene actuel
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        //Remplacement de la Scene
        stage.setScene(scene);
        stage.show();
    }

}
