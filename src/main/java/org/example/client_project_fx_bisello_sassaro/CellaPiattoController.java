
package org.example.client_project_fx_bisello_sassaro;

import Modello.Ingrediente;
import Modello.Piatto;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.ArrayList;


public class CellaPiattoController {

    @FXML
    private Label nomeLabel;
    @FXML
    private Label ingredientiLabel;
    @FXML
    private Label prezzoLabel;

    public void impostaPiatto(Piatto piatto) {

        nomeLabel.setText(piatto.getNome());
        ingredientiLabel.setText(formattaIngredienti(piatto));
        prezzoLabel.setText(
                String.format("€ %.2f", piatto.getPrezzoUnitario())
        );
    }


    private String formattaIngredienti(Piatto piatto) {

        ArrayList<Ingrediente> ingredienti = piatto.getIngredienti();
        if (ingredienti == null || ingredienti.isEmpty()) {
            return "Nessun ingrediente";
        }
        StringBuilder testo = new StringBuilder();
        for (int i = 0; i < ingredienti.size(); i++) {
            if (i > 0) {
                testo.append(", ");
            }
            testo.append(ingredienti.get(i).getNome());
        }
        return testo.toString();
    }
}
