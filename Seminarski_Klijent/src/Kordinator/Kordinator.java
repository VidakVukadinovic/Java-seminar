/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Kordinator;

import Controller.GlavnaFormaKontroler;
import Controller.KreirajNarudzbenicuKontroler;
import Controller.LoginKontroler;
import Forme.GlavnaForma;
import Forme.KreirajNarudzbenicuForma;
import Forme.Login;
import Komunikacija.Komunikacija;
import KomunikacijaZ.Odgovor;
import KomunikacijaZ.Posiljalac;
import KomunikacijaZ.Primalac;
import KomunikacijaZ.Operacije;
import KomunikacijaZ.Zahtev;
import Model.Konobar;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;

/**
 *
 * @author vidak
 */
public class Kordinator {
    
    private Forme.GlavnaForma glavna;
    public void setGlavna(GlavnaForma g) { this.glavna = g; }
    
    private Konobar ulogovani;
    private Map<String, Object> parametri;

    
    private static Kordinator instance;
    
    private Kordinator(){
        parametri = new HashMap<>();
    }
    public static Kordinator getInstance(){
        if(instance==null){
            instance=new Kordinator();
        }
        return instance;
    }
    public void otvoriLoginFormu() {

        LoginKontroler lk= new LoginKontroler(new Login());
        lk.otvoriFormu();


    }
    
    public void otvoriGlavnuFormu(){
        
        GlavnaFormaKontroler gfk = new  GlavnaFormaKontroler(new GlavnaForma());
        gfk.otvoriGlavnuFormu();
        
    }
    
    /**
     *
     * @param ulogovani
     */
    public void setUlogovani(Konobar ulogovani) {
        this.ulogovani = ulogovani;
    }
    
    
    public Konobar getUlogovani() {
        return ulogovani;
    }

    public void otvoriKreirajNarudzbenicu() {
        KreirajNarudzbenicuForma forma = new KreirajNarudzbenicuForma();

        List<Model.Jelo> meni = ucitajMeniSaServera();
        KreirajNarudzbenicuKontroler ctrl =
                new KreirajNarudzbenicuKontroler(forma, meni);

        ctrl.otvori();
        wireReturnToMain(forma);
    }
    private void wireReturnToMain(javax.swing.JFrame child) {
    child.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

    if (glavna != null) glavna.setVisible(false);          // ili glavna.setEnabled(false)

    child.addWindowListener(new java.awt.event.WindowAdapter() {
        @Override public void windowClosed(java.awt.event.WindowEvent e) {
            if (glavna != null) {
                glavna.setEnabled(true);
                glavna.setVisible(true);
                glavna.setState(java.awt.Frame.NORMAL);
                glavna.toFront();
                glavna.requestFocus();
            }
        }
    });

    // centriraj child prema glavnoj (ako je glavna poznata)
    if (glavna != null) child.setLocationRelativeTo(glavna);
}
    @SuppressWarnings("unchecked")
    private java.util.List<Model.Jelo> ucitajMeniSaServera() {
    try {
        Komunikacija.getInstance().konekcija();
        Zahtev z = new Zahtev(Operacije.UCITAJ_JELA, null);
        Komunikacija.getInstance().getPosiljalac().posalji(z);
        Odgovor odg = (Odgovor) Komunikacija.getInstance().getPrimalac().primi();

        if (odg == null) {
            javax.swing.JOptionPane.showMessageDialog(null, "Server vratio: null Odgovor");
            return java.util.Collections.emptyList();
        }
        Object payload = odg.getOdgovor();
        if (payload instanceof java.util.List<?>) {
            return (java.util.List<Model.Jelo>) payload;  // unchecked ok
        }
        if (payload instanceof Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Greška na serveru: " + ex.getClass().getSimpleName() + "\n" + ex.getMessage());
            ex.printStackTrace();
            return java.util.Collections.emptyList();
        }
        javax.swing.JOptionPane.showMessageDialog(null,
            "Neočekivan tip odgovora: " + (payload == null ? "null" : payload.getClass().getName()));
        return java.util.Collections.emptyList();
    } catch (Exception e) {
        e.printStackTrace();
        return java.util.Collections.emptyList();
    }
}
    
    public void otvoriUpravljanjeKonobarima() {
    Forme.UpravljanjeKonobarima f = new Forme.UpravljanjeKonobarima();
    new Controller.UpravljanjeKonobarimaKontroler(f).otvori(); // kontroler učitava sve konobare pri otvaranju
    wireReturnToMain(f);
    }
    public void otvoriUpravljanjeJelima() {
    Forme.UpravljanjeJelovnikom f = new Forme.UpravljanjeJelovnikom();
    new Controller.UpravljanjeJelovnikomKontroler(f).otvori();
    wireReturnToMain(f);
}
    
}
