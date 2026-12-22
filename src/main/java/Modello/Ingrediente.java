package Modello;

public class Ingrediente {
    private int idIngrediente;
    private String nome;
    private String tipologia;

    public Ingrediente(int i, String n, String t){
        idIngrediente=i;
        nome=n;
        tipologia=t;
    }

    public String getNome() {
        return nome;
    }

    public int getIdIngrediente() {
        return idIngrediente;
    }

    public String getTipologia() {
        return tipologia;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setIdIngrediente(int idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    public void setTipologia(String tipologia) {
        this.tipologia = tipologia;
    }
}
