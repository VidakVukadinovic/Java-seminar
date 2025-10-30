/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

import Model.ApstraktniDomenskiObjekat;
import Model.Konobar;
import java.util.List;
import repozitorijum_baza_implementacija.DBBroker;

/**
 *
 * @author vidak
 */
public class LoginSO extends ApstraktnaGenerickaOperacija {
    private Konobar ulogovani; 
    public Konobar getUlogovani(){
        return ulogovani; }

    @Override protected void preduslovi(Object p) throws Exception {
        if(!(p instanceof Konobar k)) throw new Exception("Očekivan Konobar");
        if(k.getKorisnickoIme()==null || k.getLozinka()==null
           || k.getKorisnickoIme().isBlank() || k.getLozinka().isBlank())
            throw new Exception("Korisničko ime i lozinka su obavezni");
    }
    @Override protected void izvrsiOperaciju(Object p, Object k) {
        try{
            Konobar in=(Konobar)p;
            String where=String.format("korisnickoIme='%s' AND lozinka='%s'", in.getKorisnickoIme(), in.getLozinka());
            List<ApstraktniDomenskiObjekat> l=((DBBroker)broker).ucitajSve(new Konobar(), where);
            if(l.isEmpty()) throw new RuntimeException("Neispravni kredencijali");
            ulogovani=(Konobar) l.get(0);
        }catch(Exception e){ throw new RuntimeException(e); }
    }
}