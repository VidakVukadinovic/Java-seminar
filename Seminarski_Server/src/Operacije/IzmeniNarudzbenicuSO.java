/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

import Model.Narudzbenica;
import Model.StavkaNarudzbenice;
import java.util.List;

/**
 *
 * @author vidak
 */
public class IzmeniNarudzbenicuSO extends ApstraktnaGenerickaOperacija{

    
    
    @Override
    protected void preduslovi(Object param) throws Exception {
        if (param == null || !(param instanceof Narudzbenica)) 
            throw new Exception("Očekivana je narudžbenica.");
        Narudzbenica n = (Narudzbenica) param;
        if (n.getIdNarudzbenica() <= 0) throw new Exception("Nedostaje ID narudžbenice.");
        // zabrani ako je već naplaćena
        if (n.isNaplacena()) throw new Exception("Naplaćenu narudžbenicu nije moguće menjati.");
    }

    @Override
    protected void izvrsiOperaciju(Object param, Object kljuc) throws Exception {
         Narudzbenica n = (Narudzbenica) param;

            // HEADER MORA POSTOJATI
            var conn = repozitorijum_baza.DBConnectionFactory.getInstance().getConnection();
            try (var ps = conn.prepareStatement(
                    "SELECT 1 FROM narudzbenica WHERE idNarudzbenica=? FOR UPDATE")) {
                ps.setInt(1, n.getIdNarudzbenica());
                try (var rs = ps.executeQuery()) {
                    if (!rs.next()) throw new Exception(
                        "Narudžbenica #"+n.getIdNarudzbenica()+" ne postoji (možda je obrisana).");
                }
            }

            // obriši stavke
            ((repozitorijum_baza_implementacija.DBBroker) broker)
                    .obrisiStavkeZaNarudzbenicu(n.getIdNarudzbenica());

            // 2) upiši nove 
            int total = 0, rb = 1;
            if (n.getStavke() != null) {
                for (Model.StavkaNarudzbenice s : n.getStavke()) {
                    s.setIdNarudzbenica(n.getIdNarudzbenica());
                    s.setRb(rb++);
                    if (s.getProdajnaCena() == 0) {
                        int unit = ((repozitorijum_baza_implementacija.DBBroker) broker)
                                    .getCenaJelaByIdInt(s.getIdJelo());
                        s.setProdajnaCena(unit);
                        s.setProdajnaVrednost(unit * s.getKolicina());
                    }
                    total += s.getProdajnaVrednost();
                    broker.dodaj(s);
                }
            }

            // 3) update 
            n.setUkupanIznos(total);
            broker.izmeni(n);
    }
    
}
