package org.example.client_project_fx_bisello_sassaro;

import ReteClient.SessioneCucina;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.net.BindException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

//classe controller che si occuopa di "comandare" la parte grafica
public class TabletClientAppController {

    //all' inzio UDP in broadcast dal server pk non sa ancora il server a cui connettersi
    private static final int PORTA_ASCOLTO_UDP = 5001;
    private static final int PORTA_TCP_DEFAULT = 5000;
    private static final String ANNUNCIO_SERVER = "RISTORANTE;5000";

    //riferimenti al javafx -> alla parte grafica
    @FXML private TextField nomeTabletField;
    @FXML private TextField idTabletField;
    @FXML private ListView<CucinaTrovata> listaCucineView;
    @FXML private Label badgeStato;
    @FXML private TextArea logArea;

    //volatile per dire se accoppiamento è andato a buon fine
    //con volatile perchè così modifica è istantanea e i diversi
    //thread vedono subito le modifiche
    private volatile boolean accoppiamentoRiuscito = false;

    //serve per evitare che ci sia doppia ricerca delle cucine in contemporanea
    //oppure che ci sia il tentato accoppiamento alla stessa cucina (a meno che richiesta
    //non sia scaduta o stata rifiutata)
    private volatile boolean richiestaInCorso = false;




    //classe interna/annidata
    //pk questa classe (quella qua sotto) esiste e ha senso
    //solo se esiste il Controller (quella generale9
    private static class CucinaTrovata {

        //package private, accessbili solo a classi dentro lo stesso package
        //ma siccome classe Cucinatrovata è private e annidata al contreoller
        //gli attributi sono accessibili solo a questo controller
        final String nome;
        final String ip;
        final int portaTcp;

        CucinaTrovata(String nome, String ip, int portaTcp) {
            this.nome = nome;
            this.ip = ip;
            this.portaTcp = portaTcp;
        }

        //per vederla con il nome "bello" nella lista
        //chiamato automaticamente da java
        @Override
        public String toString()
        {
            return nome + " (" + ip + ":" + portaTcp + ")";
        }


        //anche questo chiamato automaticamente da java
        //per esempio quando fa:
        // listaCucineView.getItems().contains(cucina) internamente usa equals
        @Override
        public boolean equals(Object o) {
            if (this == o)  //se sono anche lo stesso oggetto in memoria ovviamente sono uguali
                return true;
            if (!(o instanceof CucinaTrovata))  //se non confronto con lo stesso tipo (cucina)
                //ovviamente non è uguale
                return false;
            //cast x fare controllo sotto
            CucinaTrovata other = (CucinaTrovata) o;

            //objects.equals per confrontare stringhe
            return (portaTcp == other.portaTcp && Objects.equals(ip, other.ip));
        }

    }



    //chiamato automaticamente da javafx subito dopo aver caricato fxml (graficA)
    @FXML
    public void initialize() {
        listaCucineView.setOnMouseClicked(e -> {
            //se faccio doppio click sulla lista di cucine visualizzate

            if (e.getClickCount() == 2) {
                //cerca di instaurare connessione/accoppiamento con quella
                CucinaTrovata scelta = listaCucineView.getSelectionModel().getSelectedItem();
                if (scelta != null) {
                    connettiERichiediAccoppiamento(scelta);
                }
            }
        });
    }

    @FXML
    private void onRichiediAccoppiamentoClick() {
        //legge la cucina selezionata nella listview
        CucinaTrovata scelta = listaCucineView.getSelectionModel().getSelectedItem();
        if (scelta == null) {
            log("Seleziona prima una cucina dalla lista.");
            return;
        }
        connettiERichiediAccoppiamento(scelta);
    }


    //gestisce il click sul pulsante di ricerca.
    //scrive nel log, + svuota la lista precedente
    @FXML
    private void onCercaCucineClick() {
        listaCucineView.getItems().clear();
        log("In ascolto su UDP:" + PORTA_ASCOLTO_UDP + " per '" + ANNUNCIO_SERVER + "' (max 10s)...");

        //avvia nuovo thread per non bloccare interfaccia grafica
        Thread t = new Thread(() -> {
            //crea con il try-with-resources
            //un nuovo datagramma (UDP) su porta 5001
            try (DatagramSocket socket = new DatagramSocket(PORTA_ASCOLTO_UDP)) {
                socket.setSoTimeout(10000); //max tempo di ricezione 10secondi

                //spazio in cui verranno depositati i messaggi sotto forma di byte
                byte[] buffer = new byte[256];  //prepara buffet di 256 byte

                //ciclo x attendere pacchetti udp
                while (true) {
                    try {
                        //prepara il pacchetto  che conterrà dati ricevuti
                        //indicando quale è il buffer con relativa dimensione
                        DatagramPacket p = new DatagramPacket(buffer, buffer.length);


                        //resta in attesa fino al timeout o finchè non arriva un pacchetto
                        socket.receive(p);
                        //quando arriva, i dati vanno dentro al buffer
                        //+ aggiorna informazioni del pacchetto

                        //converti i byte ricevuti da 0 fino alla lunghezza del messaggio (tutti i byte quindi)
                        //p.getData è proprio il buffer
                        String msg = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8).trim();


                        //se il messaggio è:RISTORANTE;5000
                        if (msg.equals(ANNUNCIO_SERVER)) {
                            //prende ip mittente
                            String ipServer = p.getAddress().getHostAddress();
                            int portaTcp = PORTA_TCP_DEFAULT;

                            CucinaTrovata trovata = new CucinaTrovata("Cucina", ipServer, portaTcp);

                            //Platform.runLater obbligarorio x modifica UI da thread secondario
                            //lo aggiunge alla lista view
                            Platform.runLater(() -> {
                                //prima controlla se è già inclusa dentro la lista grafica
                                if (!listaCucineView.getItems().contains(trovata))
                                {
                                    //altrimenti aggiunge
                                    listaCucineView.getItems().add(trovata);

                                    //e scrive anche nel log
                                    log("Trovata cucina su " + ipServer + ":" + trovata.portaTcp);
                                }
                            });
                        }
                        //dopo i 10 secondi
                    } catch (SocketTimeoutException e) {
                        Platform.runLater(() -> log("Tempo di ricerca (10s) scaduto."));
                        break;
                    }
                }
                //porta già occupata
            } catch (BindException e) {
                log("Porta UDP " + PORTA_ASCOLTO_UDP + " già in uso: " + e.getMessage());
            } catch (IOException e) {
                log("Errore ricerca UDP: " + e.getMessage());
            }
        });
        //lavora in background e NON impedisce al programma di terminare
        //perchè non deve rimanere in vita dopo la chiusura dell'app
        t.setDaemon(true);
        t.start();  //avvia nuovo thread indipendente
    }


    @FXML
    private void onDisconnettiClick() {
        //segna come non connesso
        accoppiamentoRiuscito = false;

        //chiude del tutto la connessione
        SessioneCucina.getInstance().chiudiConnessione();

        //segna anche graficamente che si è disconnesso
        //false per dire rosso=sconnesso
        aggiornaStato("DISACCOPPIATO", false);
    }

    private void connettiERichiediAccoppiamento(CucinaTrovata cucina) {


        if (richiestaInCorso) {
            log("Esiste già una richiesta di accoppiamento in corso.");
            return;
        }

        richiestaInCorso=true;

        //prima di operare resetta tutto e setta la parte grafica come in attesa
        accoppiamentoRiuscito = false;
        SessioneCucina.getInstance().chiudiConnessione();
        aggiornaStato("IN ATTESA (" + cucina.ip + ":" + cucina.portaTcp + ")", false);

        Thread t = new Thread(() -> {
            Socket socket = null;
            try {
                //apre una connessione tcp verso il cucina.ip con thread dedicato
                socket = new Socket(cucina.ip, cucina.portaTcp);
                socket.setSoTimeout(10000);

                //recupera l'istanza della sessione
                SessioneCucina sessione = SessioneCucina.getInstance();

                //legge i dati inseriti dall'utente
                //uso "|" come carattere separatore nella comunicazione quindi mi assicuro
                //che utente non abbia inserito quel carattere altrimenti dopo non si convalidano
                //più i messaggi. le "|" le sostituisco con il nulla
                String nome = nomeTabletField.getText().trim().replace("|", "");
                String id = idTabletField.getText().trim().replace("|", "");

                if (nome.isEmpty()) {
                    log("Inserisci il nome del tablet.");
                    return;
                }

                if (id.isEmpty()) {
                    log("Inserisci l'ID del tablet.");
                    return;
                }

                //imposta la connessione e crea reader e writer
                sessione.impostaConnessione(socket, cucina.ip, cucina.portaTcp, id);

                //invia richiesta di accoppiamento
                sessione.inviaRiga("PAIR_REQ|" + nome + "|" + id);

                log("Inviata richiesta accoppiamento (" + nome + ", " + id + ") a " + cucina.ip + ":" + cucina.portaTcp);

                //legge la risposta del server
                String risposta = sessione.getReader().readLine();  //con readline oltre a leggere
                //toglie il carattere di fine riga

                if (risposta == null) {
                    log("Il server ha chiuso la connessione senza inviare una risposta.");
                    sessione.chiudiConnessione();
                    aggiornaStato("DISACCOPPIATO", false);

                    richiestaInCorso=false;
                    return;
                }

                if (risposta.startsWith("PAIR_OK")) {

                    socket.setSoTimeout(0); //resetta timer di timeout
                    accoppiamentoRiuscito = true;

                    aggiornaStato("ACCOPPIATO (" + cucina.ip + ":" + cucina.portaTcp + ")", true);
                    log("Accoppiamento accettato: " + risposta);

                    //apre la pagina del menu
                    Platform.runLater(() -> apriPaginaMenuEChiudiAccoppiamento());
                } else {
                    log("Accoppiamento rifiutato o non confermato: " + risposta);
                    aggiornaStato("RIFIUTATO", false);
                    sessione.chiudiConnessione();

                    richiestaInCorso=false;
                }


            }
            catch (SocketTimeoutException  ex){
                richiestaInCorso = false;

                SessioneCucina.getInstance().chiudiConnessione();

                log("Richiesta di accoppiamento scaduta.");
                aggiornaStato("RICHIESTA SCADUTA", false);
            }
            catch (IOException ex) {
                richiestaInCorso = false;

                SessioneCucina.getInstance().chiudiConnessione();

                log("Errore connessione TCP: " + ex.getMessage());
                aggiornaStato("ERRORE CONNESSIONE", false);;
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void apriPaginaMenuEChiudiAccoppiamento() {
        try {
            //recupera la scena a cui appartiene badgestato, potevo usare ovviamente anche
            //gli altri elementi associati alla grafica
            Stage stageAttuale = (Stage) badgeStato.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("menu-ordine-view.fxml"));
            Stage menuStage = new Stage();
            menuStage.setTitle("Tablet — Menu e Compilazione Ordine");
            menuStage.setScene(new Scene(loader.load(), 980, 640));
            menuStage.show();

            stageAttuale.close();
        } catch (IOException e) {
            e.printStackTrace();
            log("Errore apertura pagina menu: " + e.getMessage());
        }
    }


    private void aggiornaStato(String testo, boolean connesso) {
        Platform.runLater(() -> {
            badgeStato.setText(testo);
            if (connesso) {
                badgeStato.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 7 14; -fx-background-radius: 999;");
            } else {
                badgeStato.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 7 14; -fx-background-radius: 999;");
            }
        });
    }

    private void log(String msg) {
        Platform.runLater(() -> logArea.appendText(msg + "\n"));
    }

    //uasto nell' applicatioon
    public boolean isAccoppiamentoRiuscito() {
        return accoppiamentoRiuscito;
    }
}