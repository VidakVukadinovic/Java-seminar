/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

/**
 *
 * @author vidak
 */
import Model.Narudzbenica;
import java.util.ArrayList; import java.util.List;
import repozitorijum_baza_implementacija.DBBroker;

public class UcitajNarudzbenicePoKriterijumuSO extends ApstraktnaGenerickaOperacija {
    private List<Narudzbenica> narudzbenice;
    public List<Narudzbenica> getNarudzbenice(){ return narudzbenice; }

    @Override protected void preduslovi(Object p) {}
    @Override protected void izvrsiOperaciju(Object p, Object where) {
        try{
            var l=((DBBroker)broker).ucitajSve(new Narudzbenica(), where==null? null: where.toString());
            narudzbenice=new ArrayList<>(); for (var a:l) narudzbenice.add((Narudzbenica)a);
        }catch(Exception e){ throw new RuntimeException(e); }
    }
}
