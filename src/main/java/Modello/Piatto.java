package Modello;

import java.util.ArrayList;

public class Piatto {
    private int idPiatto;
    private String nome;
    private Double prezzoUnitario;
    private ArrayList<Ingrediente> ingredienti;

    public Piatto(int i, String n, Double p){
        idPiatto=i;
        nome=n;
        prezzoUnitario=p;
        ingredienti = new ArrayList<>();
    }

    public Piatto(int i, String n, Double p, ArrayList<Ingrediente> in){
        idPiatto=i;
        nome=n;
        prezzoUnitario=p;
        ingredienti=in;
    }

    public String getNome() {
        return nome;
    }

    public Double getPrezzoUnitario() {
        return prezzoUnitario;
    }

    public ArrayList<Ingrediente> getIngredienti() {
        return ingredienti;
    }

    public int getIdPiatto() {
        return idPiatto;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setIdPiatto(int idPiatto) {
        this.idPiatto = idPiatto;
    }

    public void setIngrediente(ArrayList<Ingrediente> ingrediente) {
        this.ingredienti = ingrediente;
    }

    public void aggiungiIngrediente(Ingrediente ingrediente) {
        if (ingrediente == null)
            return;
        for (Ingrediente esistente : ingredienti) {
            //evita di duplicare ingredienti
            if (esistente.getIdIngrediente() == ingrediente.getIdIngrediente()) {
                return;
            }
        }
        ingredienti.add(ingrediente);
    }

    public void setPrezzoUnitario(Double prezzoUnitario) {
        this.prezzoUnitario = prezzoUnitario;
    }

    @Override
    public String toString() {
        return nome + " — € " + String.format("%.2f", prezzoUnitario);
    }

}
