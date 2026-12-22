package Modello;

import java.util.ArrayList;

public class Ordine {
    private int idOrdine;
    private int idTavolo;
    private String noteAggiuntive;
    private ArrayList<RigaOrdine> righeOrdine;

    public Ordine(int ido, int idt, String n, ArrayList<RigaOrdine> a){
        idOrdine = ido;
        idTavolo=idt;
        noteAggiuntive = n;
        righeOrdine = a;
    }


    private static int progressivoOrdine = 0;

    public static int prossimoIdOrdine() {
        progressivoOrdine++;
        return progressivoOrdine;
    }

    public ArrayList<RigaOrdine> getRigheOrdine() {
        return righeOrdine;
    }


    //metodi creaati per supportare->non sicuro che li userò

    public int getIdOrdine() {
        return idOrdine;
    }

    public int getIdTavolo() {
        return idTavolo;
    }

    public String getNoteAggiuntive() {
        return noteAggiuntive;
    }

    public void setIdOrdine(int idOrdine) {
        this.idOrdine = idOrdine;
    }

    public void setIdTavolo(int idTavolo) {
        this.idTavolo = idTavolo;
    }

    public void setNoteAggiuntive(String noteAggiuntive) {
        this.noteAggiuntive = noteAggiuntive;
    }

    public void setRigheOrdine(ArrayList<RigaOrdine> righeOrdine) {
        this.righeOrdine = righeOrdine;
    }

    public double getTotale() {
        double tot = 0.0;
        for (RigaOrdine r : righeOrdine) {
            tot += r.getSubtotale();
        }
        return tot;
    }
}
