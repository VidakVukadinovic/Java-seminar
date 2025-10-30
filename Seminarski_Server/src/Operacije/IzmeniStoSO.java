/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

/**
 *
 * @author vidak
 */
import Model.Sto;
import repozitorijum_baza_implementacija.DBBroker;

public class IzmeniStoSO extends ApstraktnaGenerickaOperacija {
    @Override protected void preduslovi(Object p) throws Exception { if(!(p instanceof Sto)) throw new Exception("Očekivan Sto"); }
    @Override protected void izvrsiOperaciju(Object p, Object k){
        try{ ((DBBroker)broker).izmeni((Sto)p);} catch(Exception e){ throw new RuntimeException(e); }
    }
}