package org.example.et_gaelgodoy_jeremiasluna;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BiciRutaApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader fxmlLoader = new FXMLLoader(
                BiciRutaApplication.class.getResource("view/main-view.fxml")
        );

        Scene scene = new Scene(fxmlLoader.load(), 1220, 820);

        stage.setTitle("BiciRuta - Sistema de Arriendo");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
