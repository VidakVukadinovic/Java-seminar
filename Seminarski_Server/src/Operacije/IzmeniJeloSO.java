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
import repozitorijum_baza_implementacija.DBBroker;

public class IzmeniJeloSO extends ApstraktnaGenerickaOperacija {
    @Override protected void preduslovi(Object p) throws Exception { if(!(p instanceof Jelo)) throw new Exception("Očekivano Jelo"); }
    @Override protected void izvrsiOperaciju(Object p, Object k){
        try{ ((DBBroker)broker).izmeni((Jelo)p);} catch(Exception e){ throw new RuntimeException(e); }
    }
}
