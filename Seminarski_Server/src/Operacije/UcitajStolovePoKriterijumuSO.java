/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

import Model.Sto;
import java.util.ArrayList;
import java.util.List;
import repozitorijum_baza_implementacija.DBBroker;

/**
 *
 * @author vidak
 */

public class UcitajStolovePoKriterijumuSO extends ApstraktnaGenerickaOperacija {
    private List<Sto> stolovi; 
    public List<Sto> getStolovi(){ 
        return stolovi; 
    }
    @Override protected void preduslovi(Object p) {}
    @Override protected void izvrsiOperaciju(Object p, Object where){
        try{
            var l=((DBBroker)broker).ucitajSve(new Sto(), where==null? null: where.toString());
            stolovi=new ArrayList<>(); 
            for (var a:l) stolovi.add((Sto)a);
        }catch(Exception e){ 
            throw new RuntimeException(e); }
    }
}
