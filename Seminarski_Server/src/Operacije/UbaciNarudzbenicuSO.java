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
import Model.StavkaNarudzbenice;
import java.util.List;
import repozitorijum_baza_implementacija.DBBroker;

public class UbaciNarudzbenicuSO extends ApstraktnaGenerickaOperacija {

    private Integer idNarudzbenice;
    public Integer getIdNarudzbenice() { return idNarudzbenice; }

    @Override
    protected void preduslovi(Object p) throws Exception {
        if (!(p instanceof Object[] arr) || arr.length != 2)
            throw new Exception("Očekivan format: Object[]{Narudzbenica, List<Stavka>}");
        if (!(arr[0] instanceof Narudzbenica))
            throw new Exception("Prvi element mora biti Narudzbenica.");
        if (!(arr[1] instanceof java.util.List) || ((java.util.List<?>) arr[1]).isEmpty())
            throw new Exception("Narudžbenica nema stavke.");
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void izvrsiOperaciju(Object param, Object i) throws Exception {
            Narudzbenica nar;
            @SuppressWarnings("unchecked")
            java.util.List<StavkaNarudzbenice> stavke;

            if (param instanceof Object[]) {
                Object[] arr = (Object[]) param;
                nar = (Narudzbenica) arr[0];
                stavke = (java.util.List<StavkaNarudzbenice>) arr[1];
                nar.setStavke(stavke);
            } else {
                nar = (Narudzbenica) param;
                stavke = nar.getStavke();
            }
            System.out.println("== STAVKE IZ UI ==");
            for (var s : stavke) {
                System.out.printf("jelo=%d qty=%d unit=%d line=%d obj#=%s%n",
                    s.getIdJelo(), s.getKolicina(), s.getProdajnaCena(), s.getProdajnaVrednost(),
                    Integer.toHexString(System.identityHashCode(s)));
            }
            java.util.LinkedHashMap<Integer, Model.StavkaNarudzbenice> compact = new java.util.LinkedHashMap<>();
            for (Model.StavkaNarudzbenice s : stavke) {
                int jeloId = s.getIdJelo();
                Model.StavkaNarudzbenice acc = compact.get(jeloId);
                if (acc == null) {
                    // klon minimalnih polja da ne menjaš original liste
                    acc = new Model.StavkaNarudzbenice();
                    acc.setIdJelo(jeloId);
                    acc.setKolicina(0);
                    compact.put(jeloId, acc);
                }
                acc.setKolicina(acc.getKolicina() + Math.max(0, s.getKolicina()));
            }

            // 3) Popuni jediničnu cenu iz baze, izračunaj liniju i TOTAL
            int total = 0;
            for (Model.StavkaNarudzbenice s : compact.values()) {
                int unit = ((repozitorijum_baza_implementacija.DBBroker) broker)
                              .getCenaJelaByIdInt(s.getIdJelo());   // koristi pravu kolonu (cena/prodajna_cena)
                s.setProdajnaCena(unit);
                int line = unit * s.getKolicina();
                s.setProdajnaVrednost(line);
                total += line;
            }
            nar.setUkupanIznos(total); // TAČAN total samo iz "kompaktnih" linija

            // 4) INSERT header → ID
            int id = ((repozitorijum_baza_implementacija.DBBroker) broker).sacuvajNarudzbenicuIVratiId(nar);
            if (id <= 0) throw new Exception("Nije dobijen generisani ID narudžbenice.");
            nar.setIdNarudzbenica(id);
            this.idNarudzbenice = id;

            // 5) Renumeriši RB 1..N na kompaktnim stavkama i insertoj IH (ne originalnu listu)
            int rb = 1;
            for (Model.StavkaNarudzbenice s : compact.values()) {
                s.setRb(rb++);
                s.setIdNarudzbenica(id);
                broker.dodaj(s);
            }
    }
}