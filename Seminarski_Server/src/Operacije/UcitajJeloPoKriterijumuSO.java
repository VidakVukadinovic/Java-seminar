/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

/**
 *
 * @author vidak
 */
import Model.Jelo;
import java.util.ArrayList; import java.util.List;
import repozitorijum_baza_implementacija.DBBroker;

public class UcitajJeloPoKriterijumuSO extends ApstraktnaGenerickaOperacija {
    private List<Jelo> jela; public List<Jelo> getJela(){return jela;}
    @Override protected void preduslovi(Object p) {}
    @Override protected void izvrsiOperaciju(Object p, Object where){
        try{
            var l=((DBBroker)broker).ucitajSve(new Jelo(), where==null? null: where.toString());
            jela=new ArrayList<>(); for (var a:l) jela.add((Jelo)a);
        }catch(Exception e){ throw new RuntimeException(e); }
    }
}
