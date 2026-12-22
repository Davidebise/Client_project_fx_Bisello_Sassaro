package ReteClient;

import Modello.Ordine;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class SessioneCucina {

    private static SessioneCucina instance;
    private Gson gson;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String ipCucina;    //ip relativo alla cucina a cui si deve connettere
    private int portaTcp;       //porta sulla quale si deve collegare
    private String idTablet;    //  nome del tablet associato
    private volatile boolean connesso;  //indica se è connesso o no

    //design patter singleton
    private SessioneCucina() {

    }

    //design patter singleton
    public static synchronized SessioneCucina getInstance() {
        if (instance == null) {
            instance = new SessioneCucina();
        }
        return instance;
    }


    public synchronized void impostaConnessione(Socket socket, String ipCucina, int portaTcp, String idTablet) throws IOException {
        chiudiConnessione();    //chiude eventuali connesioni già aperte
        this.socket = socket;
        this.ipCucina = ipCucina;//memorizza ip del server (cucina)
        this.portaTcp = portaTcp; //idem x porta del server
        this.idTablet = idTablet;
        this.gson = new Gson();

        this.out = new PrintWriter(
                //socket.get... ottiene il flusso di byte in uscita verso il server
                //standad... converte i caratteri in byte
                //auto-flush = true_>svuota il buffer automaticamente ad ogni println
                new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)),
                true
        );
        this.in = new BufferedReader(
                //socket.get... ottiene il flusso di byte in entrata prese dal server
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
        );
        this.connesso = true;   //segna la connessione come attivata
    }

    public synchronized boolean inviaRiga(String messaggio) {
        //se non c'è sessione attiva, non c'è il writer, il socket è inesistente o chiuso
        if (!isConnesso() || out == null) {
            return false;
            //da false come errore
        }
        out.println(messaggio); //scrive nel writer per inviare i dati (con anche il \n alla fine)
        //e automaticamente svuota il buffer (grazie ad auto-flush)

        //siccome printwriter non lancia errori, per verificare se è andato tutot a buon fine
        //controllo se c'è qualche errore nello "stack di errori di printwriter"
        //se c'è un errore -> true -> con il "!" davanti -> false
        if (out.checkError()) {
            chiudiConnessione();
            return false;
        }

        return true;

    }

    public BufferedReader getReader() {
        return in;
    }

    public boolean isConnesso() {
        return connesso && socket != null && !socket.isClosed();
    }

    public boolean inviaOrdineJson(Ordine ordine) {
        if (ordine == null) {
            return false;
        }
        String messaggio = gson.toJson(ordine);
        return inviaRiga(messaggio);
    }


    public synchronized void chiudiConnessione() {
        connesso = false;   //segna la connessione come chiusa

        //separa la chiusura di ogni cosa perchè se per esempio
        //out (il primo) tira un' eccezione, tutto il resto viene saltato perchè catturato dal catch

        //svuota eventuali dati rimasti dentro e tutte le cose associate agli oggetti che sono
        //stati creati dentro (vedi inizializzazione)
        try {
            if (out != null)
                out.close();
        }
        catch (Exception ignor) {}

        try {
            if (in != null)
                in.close();
        }
        catch (Exception ignor) {}

        try {
            if (socket != null && !socket.isClosed())
                socket.close();
        }
        catch (Exception ignor) {}

        //metterli a null non implica chiudere la connessione automaticamente

        out = null;
        in = null;
        socket = null;
    }
}