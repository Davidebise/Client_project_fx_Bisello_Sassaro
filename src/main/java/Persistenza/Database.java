package Persistenza;

import Modello.Ingrediente;
import Modello.Piatto;

import java.sql.*;
import java.util.*;

public class Database {

    // tabella "contiene" è tabella ponte tra ingrediente e piatto (N:N)
    // tabella "appartiene" è tabella ponte tra ordine e piatto

    private static Connection connection = null;
    private static Database instance = null;

    private Database() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:ristorante.db");
    }

    public static Database getInstance() throws SQLException {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public ArrayList<Piatto> getPiatti() {
        Map<Integer, Piatto> piattiMap = new LinkedHashMap<>();

        String sql = "SELECT p.idPiatto, p.nome, p.prezzoUnitario, " +
                "       i.idIngrediente, i.nome AS nomeIngrediente, i.tipologia " +
                "FROM Piatto p " +
                "LEFT JOIN Contiene c ON c.idPiatto = p.idPiatto " +
                "LEFT JOIN Ingrediente i ON i.idIngrediente = c.idIngrediente " +
                "ORDER BY p.idPiatto, i.idIngrediente";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int idPiatto = rs.getInt("idPiatto");

                //per esempio "margherita" compare 3 volte per colpa dei 3 ingredienti diversi->
                //quindi 3 righe con margherita+ingrediente diverso da riga a riga
                Piatto piatto = piattiMap.get(idPiatto);

                //controlla se lo ha già inserito (esempio margherita sopra)
                //altrimenti lo inserisce
                if (piatto == null) {
                    String nomePiatto = rs.getString("nome");
                    double prezzo = rs.getDouble("prezzoUnitario");
                    piatto = new Piatto(idPiatto, nomePiatto, prezzo);
                    piattiMap.put(idPiatto, piatto);
                }

                int idIngr = rs.getInt("idIngrediente");

                //verifica se ultima colonna letta dal resul set era null
                //quindi controlla se effettivamente il idIngrediente era null o no
                //fallisce quando un piatto non ha ancora ingredienti associati (e viene
                //comunque mostrato perchè nella query uso left join)
                if (!rs.wasNull()) {
                    String nomeIngr = rs.getString("nomeIngrediente");
                    String tipologia = rs.getString("tipologia");

                    //non posso usare il semplice setIngredienti pk sennò ogni volta sovrascrive la lista
                    piatto.aggiungiIngrediente(new Ingrediente(idIngr, nomeIngr, tipologia));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new ArrayList<>(piattiMap.values());
    }
}