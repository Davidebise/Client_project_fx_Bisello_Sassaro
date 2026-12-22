package org.example.client_project_fx_bisello_sassaro;

import Modello.Ingrediente;
import Modello.Ordine;
import Modello.Piatto;
import Modello.RigaOrdine;
import Persistenza.Database;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import ReteClient.SessioneCucina;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuOrdineController {

    @FXML private Spinner<Integer> tavoloSpinner;
    @FXML private TextField noteField;
    @FXML private Label totaleLabel;
    @FXML private ListView<Piatto> menuListView;
    @FXML private Spinner<Integer> quantitaSpinner;
    @FXML private ListView<RigaOrdine> ordineListView;
    @FXML private Label messaggioLabel;

    //continee i piatti che utente ha messo dentro ordine,
    //ogni elemento è "RigaOrdine" ->piatto+quantita
    //observable pk la list view dell'ordine si aggiorna automaticamente
    private final ObservableList<RigaOrdine> righeOrdine = FXCollections.observableArrayList();


    //chiamato in automatico all'avvio dopo aver caricato javafx grafico
    @FXML
    public void initialize() {
        //setta e configura gli spinner (input numerico)
        configuraSpinnerMinimoUno(tavoloSpinner, 100, 1);
        configuraSpinnerMinimoUno(quantitaSpinner, 50, 1);
        ordineListView.setItems(righeOrdine);   //colelgamento lista logica con listview grafica
        caricaMenuDalDb();  //carica i piatti dal DB e li mostra
        aggiornaTotale();   //e calcola il totale all' inzio =0

        //nome + ingredienti in piccolo a sinistra (con a capo automatico), prezzo a destra
        //quindi organizza la riga in questa maniera: (al posto di fare piatto.tostring()
        menuListView.setCellFactory(lv -> new ListCell<Piatto>() {

            //parent è classe che rappresenta elemento grafico
            //che può contenere altri elementi ->contenitore
            //contiene struttura della singola cella del menu
            private HBox grafica;
            private CellaPiattoController controllerCella;

            {
                try {

                    //crea oggetto che si occuperò del file cercato all'interno
                    FXMLLoader loader = new FXMLLoader(
                            //cerca il file fxml
                            getClass().getResource("/org/example/client_project_fx_bisello_sassaro/cella_piatto.fxml")
                    );

                    //carica effettivamente il file fxml
                    //parte visiva di ogni singola riga
                    grafica = loader.load();    //riusata dopo sotto quando devo effettivamente usarla
                    //la larghezza della grafica si adatta a quella della cella (con bing si adatta automaticamente)
                    //mantiene sempre un bordo/padding di 20px
                    //padding di 10px per lateo
                    grafica.prefWidthProperty().bind(widthProperty().subtract(20));

                    //acquisisce anche il controller per poter poi usare i metodi
                    controllerCella = loader.getController();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }


            //richiamato internamente da javafx
            @Override
            //empt indica se la cella ha già qualcosa di scritto quindi se è occupata o meno
            protected void updateItem(Piatto piatto, boolean empty) {
                //richiama updateItem di classe padre listCell
                super.updateItem(piatto, empty);

                //true->cella non deve mostrare niente
                //false ->cella deve mostrare quel piatto


                if (empty || piatto == null) {
                    setGraphic(null);   //cancella i riferimenti grafici
                    setText(null);
                } else {
                    //altrimenti crea la cella graficamente
                    controllerCella.impostaPiatto(piatto);
                    setGraphic(grafica);
                    setText(null);  //perchè il testo è già nella grafica e quindi ci potrebbero essere
                    //dei testi in più
                }
            }
        });
    }


    private void configuraSpinnerMinimoUno(Spinner<Integer> spinner, int max, int valoreIniziale) {
        if (spinner == null)
            return;
        //setta il minimo e il massimo per quello spinner
        spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, max, valoreIniziale));

        spinner.setEditable(true);
        //iseditable->true se posso scrivere manualmente, false se posso usare solo le freccette


        //sia quando esci dal campo che quando premi enter controlla il valore
        //se va bene ed è accettabile
        //verifica che sia modificabile e che ci sia input di testo interno
        if (spinner.getEditor() != null) {

            //permette di inserire solamente numeri
            spinner.getEditor().setTextFormatter(   //imposta il filtro che controlla modifiche al testo
                    //eseguito ad ogni modifca del testo->evento onchange
                    new TextFormatter<String>(c -> {
                        String testo = c.getControlNewText();   //testo appena scritto
                        if (testo.matches("\\d*")) {    //cifre da 0 a 9
                            return c;   //allora returna il testo che va bene
                        }
                        return null;    //altrimeni null, modifica rifiutata
                    })
            );

            //qua controlla e avvisiamo quando cambia il focus attraverso un listener
            spinner.getEditor().focusedProperty().addListener((obs, oldVal, newVal) -> {
                //newval=true->utente entra nel campo e scrive
                //newval=flase ->utente esce dal campo e perde il focus
                if (!newVal) {
                    //controlla che sia dentro al max, altrimenti riporta al valore precedente valido
                    normalizzaSpinner(spinner, max, valoreIniziale);
                }
            });
            //stesso controllo se si preme invio nel campo di testo
            spinner.getEditor().setOnAction(e -> normalizzaSpinner(spinner, max, valoreIniziale));
        }
    }

    private int leggiValoreSpinner(Spinner<Integer> spinner, int max, int valoreIniziale) {
        //prima controlla e corregge il valore
        normalizzaSpinner(spinner, max, valoreIniziale);
        Integer val = spinner.getValue();   //legge il valore
        if (val != null && val >= 1) {
            return val; //ritorna il valore reale
        } else {
            return 1;   //ritorna il minimo (che è già fissato xk è in comune con tutti gli spinner)
        }
    }

    private void normalizzaSpinner(Spinner<Integer> spinner, int max, int fallback) {
        //controlla che spinner esista e che abbia le regole di factory settate
        if (spinner == null || spinner.getValueFactory() == null) {
            return;
        }
        //verifica che sia modificabile e che abbia campo di testo interno

        //iseditable->true se posso scrivere manualmente, false se posso usare solo le freccette

        if (spinner.isEditable() && spinner.getEditor() != null) {
            //legge input
            String testo = spinner.getEditor().getText().trim();
            try {
                int parsed = Integer.parseInt(testo);
                //normalizza sulla base del min e del max
                if (parsed < 1) {
                    parsed = 1;
                }
                if (parsed > max) {
                    parsed = max;
                }
                spinner.getValueFactory().setValue(parsed); //gli mette valore normalizzato
            } catch (NumberFormatException e) {
                //se non può essere convertito in numero
                //recupeera il valore attuale
                Integer current = spinner.getValue();
                //se il valore precedente è valido lo usa
                if (current != null && current >= 1) {
                    spinner.getValueFactory().setValue(current);
                } else {
                    //altrimenti mette fallback che corrisponde al valore iniziale, quindi ad 1
                    spinner.getValueFactory().setValue(fallback);
                }
            }
        }
    }

    private void caricaMenuDalDb() {
        try {
            List<Piatto> piatti = Database.getInstance().getPiatti();

            //dopo che li legge collega i piatti appena scaricati dal db alla listview grafica
            menuListView.setItems(FXCollections.observableArrayList(piatti));

            //aggiorna etichetta grafica
            messaggioLabel.setText("Menu caricato dal DB: " + piatti.size() + " piatti disponibili.");
        } catch (SQLException e) {
            e.printStackTrace();
            messaggioLabel.setText("Errore caricamento menu dal DB: " + e.getMessage());
        }
    }

    @FXML
    private void onAggiungiPiattoClick() {
        Piatto selezionato = menuListView.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            messaggioLabel.setText("Seleziona prima un piatto dal menu.");
            return;
        }

        //prende quanti di quei piatti vuole
        int qta = leggiValoreSpinner(quantitaSpinner, 50, 1);

        //scorre tutte  le righe presenti nell' ordine
        for (RigaOrdine riga : righeOrdine) {
            //se essite già
            if (riga.getPiatto().getIdPiatto() == selezionato.getIdPiatto()) {
                //aumenta la quantità
                riga.setQuantita(riga.getQuantita() + qta);

                //aggiorna la parte grafica
                ordineListView.refresh();

                //aggiorna anche il totale del prezzo
                aggiornaTotale();

                //resetta il valore dello spinner per il prossimo input
                quantitaSpinner.getValueFactory().setValue(1);
                messaggioLabel.setText("Aggiornata quantità per: " + selezionato.getNome());
                return;
            }
        }

        //altrimetni aggiunge una nuova riga con il nuovo piatto
        righeOrdine.add(new RigaOrdine(selezionato, qta));
        aggiornaTotale();
        quantitaSpinner.getValueFactory().setValue(1);
        messaggioLabel.setText("Aggiunto: " + qta + "x " + selezionato.getNome());
    }

    @FXML
    private void onRimuoviRigaClick() {
        RigaOrdine selezionata = ordineListView.getSelectionModel().getSelectedItem();
        if (selezionata != null) {
            righeOrdine.remove(selezionata);
            aggiornaTotale();
            messaggioLabel.setText("Rimosso dall'ordine.");
        }
    }

    @FXML
    private void onProcediInvioClick() {

        int idTavolo = leggiValoreSpinner(tavoloSpinner, 100, 1);

        if (righeOrdine.isEmpty()) {
            messaggioLabel.setText("Aggiungi almeno un piatto all'ordine prima di inviare.");
            return;
        }

        String note = "";
        if (noteField != null && noteField.getText() != null) {
            note = noteField.getText().trim();
        }
        Ordine ordine = new Ordine(
                Ordine.prossimoIdOrdine(),
                idTavolo,
                note,
                new ArrayList<>(righeOrdine)
        );

        new Thread(() -> {
            //salva esito dell' invio
            boolean inviato = SessioneCucina.getInstance().inviaOrdineJson(ordine);
            javafx.application.Platform.runLater(() -> {
                if (inviato) {
                    //pulisce dall' ordine (in quanto è stato inviato)
                    //e avverete come sempre nel log
                    resettaSchermataOrdine();
                    messaggioLabel.setText("Ordine inviato per il Tavolo " + idTavolo + ". Schermata azzerata.");
                } else {
                    messaggioLabel.setText("Errore nell'invio dell'ordine: non inviato per evitare duplicati.");
                }
            });
        }).start();
    }

    private void resettaSchermataOrdine() {
        righeOrdine.clear();
        ordineListView.refresh();
        if (noteField != null) {
            noteField.clear();
        }
        if (tavoloSpinner != null && tavoloSpinner.getValueFactory() != null) {
            tavoloSpinner.getValueFactory().setValue(1);
        }
        if (quantitaSpinner != null && quantitaSpinner.getValueFactory() != null) {
            quantitaSpinner.getValueFactory().setValue(1);
        }
        //rimette a 0
        aggiornaTotale();
    }

    private void aggiornaTotale() {
        double totale = 0.0;
        for (RigaOrdine riga : righeOrdine) {
            totale += riga.getPiatto().getPrezzoUnitario() * riga.getQuantita();
        }
        totaleLabel.setText("Totale: € " + String.format("%.2f", totale));
    }
}