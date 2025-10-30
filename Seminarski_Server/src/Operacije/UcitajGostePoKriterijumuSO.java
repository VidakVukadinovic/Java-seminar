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
import java.util.ArrayList; import java.util.List;
import repozitorijum_baza_implementacija.DBBroker;

public class UcitajGostePoKriterijumuSO extends ApstraktnaGenerickaOperacija {
    private List<Gost> gosti; public List<Gost> getGosti(){return gosti;}
    @Override protected void preduslovi(Object p) {}
    @Override protected void izvrsiOperaciju(Object p, Object where) {
        try{
            var l=((DBBroker)broker).ucitajSve(new Gost(), where==null? null: where.toString());
            gosti=new ArrayList<>(); for (var a:l) gosti.add((Gost)a);
        }catch(Exception e){ throw new RuntimeException(e); }
    }
}