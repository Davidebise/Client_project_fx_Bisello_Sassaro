package Modello;

//CORRISPONDE ALLA TABELLA PONTE "APPARTIENE"
//TRA ORDINE E PIATTO
//CONTIENE IL PIATTO RELATIVO -> RELAZIONE CON PIATTO
//E' CONTENUTA IN ORDINE -> RELAZIONE CON ORDINE
//+Quantiata

public class RigaOrdine {
    private Piatto piatto;
    private int quantita;

    public RigaOrdine(Piatto p, int q){
        piatto=p;
        quantita=q;
    }

    public int getQuantita() {
        return quantita;
    }

    public void setQuantita(int quantita) {
        this.quantita = quantita;
    }

    public Piatto getPiatto() {
        return piatto;
    }

    public void setPiatto(Piatto piatto) {
        this.piatto = piatto;
    }

    public double getSubtotale() {
        return piatto.getPrezzoUnitario() * quantita;
    }

    @Override
    public String toString() {
        return quantita + "x " + piatto.getNome() + " — € " + String.format("%.2f", piatto.getPrezzoUnitario() * quantita);
    }
}
