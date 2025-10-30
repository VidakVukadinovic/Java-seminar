/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

/**
 *
 * @author vidak
 */
import Model.Gost;
import repozitorijum_baza_implementacija.DBBroker;

public class ObrisiGosteSO extends ApstraktnaGenerickaOperacija {
    @Override protected void preduslovi(Object p) throws Exception { if(!(p instanceof Gost)) throw new Exception("Očekivan Gost"); }
    @Override protected void izvrsiOperaciju(Object p, Object k) {
        try{ ((DBBroker)broker).obrisi((Gost)p); }
        catch(Exception e){ throw new RuntimeException(e); }
    }
}
