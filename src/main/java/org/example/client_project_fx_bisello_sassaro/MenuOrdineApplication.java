package org.example.client_project_fx_bisello_sassaro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MenuOrdineApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("menu-ordine-view.fxml"));
        Scene scene = new Scene(loader.load(), 980, 640);
        stage.setTitle("Tablet — Menu e Compilazione Ordine");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}