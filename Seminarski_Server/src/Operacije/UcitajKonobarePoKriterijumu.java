/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;
import Model.ApstraktniDomenskiObjekat;
import Model.Konobar;
import java.util.ArrayList;
import java.util.List;

import repozitorijum.Repozitorijum;
/**
 *
 * @author vidak
 */
public class UcitajKonobarePoKriterijumu extends ApstraktnaGenerickaOperacija{
    
    private final List<Konobar> konobari = new ArrayList<>();

    public List<Konobar> getKonobari() {
        return konobari;
    }

    @Override
    protected void preduslovi(Object param) throws Exception {
        // Handler šalje null kao prvi argument → ništa ne proveravamo.
        // (Ako bi nekad slao nešto drugo, ovde dodaj proveru tipa.)
    }

    @Override
    protected void izvrsiOperaciju(Object param, Object kljuc) throws Exception {
        // kljuc = WHERE uslov ili null
        String uslov = null;

        if (kljuc != null) {
            if (!(kljuc instanceof String)) {
                throw new Exception("Očekivan je String za WHERE uslov (ili null).");
            }
            String w = ((String) kljuc).trim();
            if (!w.isEmpty()) {
                uslov = w;
            }
        }

        // Ako nema uslova, obezbedi stabilno sortiranje
        if (uslov == null) {
            // ucitajSve dodaje "WHERE <uslov>", zato koristimo 1=1 da bismo mogli ORDER BY
            uslov = "1=1 ORDER BY prezime, ime";
        } else {
            // Ako korisnik nije dodao ORDER BY, dodaj podrazumevano
            String lower = uslov.toLowerCase();
            if (!lower.contains("order by")) {
                uslov = uslov + " ORDER BY prezime, ime";
            }
        }

        List<ApstraktniDomenskiObjekat> raw =
                ((Repozitorijum) broker).ucitajSve(new Konobar(), uslov);

        konobari.clear();
        for (ApstraktniDomenskiObjekat ado : raw) {
            konobari.add((Konobar) ado);
        }
    }
    
}
