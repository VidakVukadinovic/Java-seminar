/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

import repozitorijum.Repozitorijum;
import repozitorijum_baza.DBRepository;
import repozitorijum_baza_implementacija.DBBroker;

/**
 *
 * @author vidak
 */
public abstract class ApstraktnaGenerickaOperacija {

    protected final Repozitorijum broker;

    public ApstraktnaGenerickaOperacija() {
        //  implementacija repozitorijuma
        this.broker = (Repozitorijum) new DBBroker();
    }

  
    public final void izvrsi(Object objekat, Object kljuc) throws Exception {
        try {
            preduslovi(objekat);
            zapocniTransakciju();
            izvrsiOperaciju(objekat, kljuc);
            potvrdiTransakciju();
        } catch (Exception e) {
            ponistiTransakciju();
            throw e;
        } finally {
            ugasiKonekciju(); 
        }
    }

    // 1) Provera ulaznih podataka (tip, null, obavezna polja…)
    protected abstract void preduslovi(Object param) throws Exception;

    // 2) Start transakcije (otvara konekciju, autoCommit=false)
    private void zapocniTransakciju() throws Exception {
        ((DBRepository) broker).uspostaviKonekcijuSaBazom();
    }

    // 3) Posao operacije (INSERT/UPDATE/DELETE/SELECT…) – implementira konkretna SO
    protected abstract void izvrsiOperaciju(Object param, Object kljuc) throws Exception;

    // 4) Commit
    private void potvrdiTransakciju() throws Exception {
        ((DBRepository) broker).potvrdiTransakciju();
    }

    // 5) Rollback na grešku
    private void ponistiTransakciju() throws Exception {
        ((DBRepository) broker).ponistiTransakciju();
    }

    // 6) Zatvori konekciju (uvek u finally)
    private void ugasiKonekciju() throws Exception {
        ((DBRepository) broker).raskiniKonekcijuSaBazom();
    }
}