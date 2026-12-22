package org.example.client_project_fx_bisello_sassaro;

import ReteClient.SessioneCucina;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class TabletClientAppApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("SchermataConnessione.fxml"));
        Scene scene = new Scene(loader.load(), 900, 620);

        TabletClientAppController controller = loader.getController();

        stage.setTitle("Postazione Tablet Sala — Accoppiamento Cucina");
        stage.setScene(scene);

        //quando utente prova a chiudere finestra
        stage.setOnCloseRequest(e -> {
            if (!controller.isAccoppiamentoRiuscito()) {
                //se accopiamento non va chiude anche eventuale sessione
                //altrimeni la lascia attiva x poter comunicare con altra pagina di fxml
                SessioneCucina.getInstance().chiudiConnessione();
            }
        });
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}