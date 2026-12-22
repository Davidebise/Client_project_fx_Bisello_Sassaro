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

}
