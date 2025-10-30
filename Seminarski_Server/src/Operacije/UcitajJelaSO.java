/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

import Model.ApstraktniDomenskiObjekat;
import Model.Jelo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import repozitorijum_baza.DBConnectionFactory;
import repozitorijum_baza.DBRepository;
import repozitorijum_baza_implementacija.DBBroker;

/**
 *
 * @author vidak
 */
    public class UcitajJelaSO extends ApstraktnaGenerickaOperacija {
    private List<Jelo> jela;

    public List<Jelo> getJela() {
        return jela == null ? Collections.emptyList() : jela;
    }

    @Override
    protected void preduslovi(Object p) throws Exception { }

    @Override
    protected void izvrsiOperaciju(Object p, Object i) throws Exception {
        List<ApstraktniDomenskiObjekat> svi = ((repozitorijum_baza_implementacija.DBBroker) broker)
                .ucitajSve(new Jelo(), null);   // bez WHERE uslova
        jela = new ArrayList<>();
        for (ApstraktniDomenskiObjekat ado : svi) jela.add((Jelo) ado);
    }

}

