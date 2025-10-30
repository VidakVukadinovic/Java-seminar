/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Komunikacija;

import KomunikacijaZ.Primalac;
import KomunikacijaZ.Posiljalac;
import KomunikacijaZ.Operacije;
import Model.Konobar;
import java.net.Socket;
import KomunikacijaZ.Zahtev;
import KomunikacijaZ.Odgovor;
/**
 *
 * @author vidak
 */
import java.io.IOException;
public class Komunikacija {
    
    private Socket s;
    private Primalac primalac;
    private Posiljalac posiljalac;
    
    private static Komunikacija instance;

    public Komunikacija() {
    }
    
    public Posiljalac getPosiljalac() { return posiljalac; }
    public Primalac   getPrimalac()   { return primalac; }

    public static Komunikacija getInstance(){
        if(instance==null){
            instance=new Komunikacija();
        }
        return instance;
    }
    
    public void konekcija(){
        try {
            s=new Socket("localhost",9000);
            primalac=new Primalac(s);
            posiljalac=new Posiljalac(s);
        } catch (IOException ex) {
            System.out.println("GRESKA");
            
        }
    }
    
    public Konobar login(String username, String password) {
    Konobar k = new Konobar(-1, null, null, username, password);
    Zahtev z = new Zahtev(Operacije.LOGIN, k);
    try {
        posiljalac.posalji(z);
        Object o = primalac.primi();

        if (!(o instanceof Odgovor odg)) {
            System.err.println("Neočekivan tip odgovora: " + (o == null ? "null" : o.getClass()));
            return null;
        }

        Object payload = odg.getOdgovor();

        if (payload == null) {
            System.err.println("Prazan odgovor sa servera (null).");
            return null;
        }
        if (payload instanceof Exception e) {
            // Server je vratio Exception kao 'odgovor'
            e.printStackTrace();
            System.err.println("Greška na serveru: " + e);
            return null;
        }
        if (!(payload instanceof Konobar)) {
            System.err.println("Očekivan Konobar, ali stiglo: " + payload.getClass().getName());
            return null;
        }

        return (Konobar) payload;

    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}
    
}
