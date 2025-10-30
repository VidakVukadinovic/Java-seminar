/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Forme.IzborStavkeDijalog;
import Forme.KreirajNarudzbenicuForma;
import Komunikacija.Komunikacija;
import KomunikacijaZ.Odgovor;
import KomunikacijaZ.Operacije;
import KomunikacijaZ.Zahtev;
import Model.Jelo;
import Model.StavkaNarudzbenice;
import Model.Sto;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import static javax.swing.text.html.HTML.Tag.S;

/**
 *
 * @author vidak
 */
public class KreirajNarudzbenicuKontroler {
    private final KreirajNarudzbenicuForma f;

    private List<Jelo> meni = new ArrayList<>();
    private final Map<Integer, Jelo> jeloById = new HashMap<>();

    private final Map<Integer, List<StavkaNarudzbenice>> stavkePoStolu = new HashMap<>();
    
    private final java.util.Map<Integer, Integer> narudzbenicaIdPoStolu = new java.util.HashMap<>();

        public Integer getNarudzbenicaIdZaSto(int sto) {
            return narudzbenicaIdPoStolu.get(sto);
        }
    
    private final Map<Integer, Model.Gost> gostPoStolu = new HashMap<>();


    public enum StatusStola { SLOBODAN, ZAUZET }
    private final Map<Integer, StatusStola> statusPoStolu = new HashMap<>();

    
    // === [INSERT] Metode za gosta po stolu ===
        public void postaviGostaZaSto(int stoId, Model.Gost g) {
            gostPoStolu.put(stoId, g);
        }
        public Model.Gost getGostZaSto(int stoId) {
            return gostPoStolu.get(stoId);
        }
        // === [INSERT] Javno API za menjanje statusa (poziva ih dijalog/forma) ===
        public void zauzmiSto(int stoId) {
            setStatusUI(stoId, StatusStola.ZAUZET);
            azurirajStoUBazi(stoId, "ZAUZET");
        }
        // === [INSERT] UI deo (boja/tooltip) — prilagodi po želji ===
        private void setStatusUI(int stoId, StatusStola st) {
            statusPoStolu.put(stoId, st);
            javax.swing.JButton btn = dugmeZaSto(stoId);
            if (btn != null) {
                btn.setBackground(st == StatusStola.ZAUZET
                        ? new java.awt.Color(255, 220, 220)  // zauzet
                        : new java.awt.Color(220, 255, 220)); // slobodan
                osveziTooltip(btn, stoId);
                btn.repaint();
            }
        }
        private void osveziTooltip(javax.swing.JButton btn, int stoId) {
            StatusStola st = statusPoStolu.getOrDefault(stoId, StatusStola.SLOBODAN);
            Model.Gost g   = gostPoStolu.get(stoId);
            String tip = "<html>Status: " + (st==StatusStola.ZAUZET ? "Zauzet" : "Slobodan")
                       + (g!=null ? "<br>Gost: " + g.getIme()+" "+g.getPrezime()+" (ID "+g.getIdGosta()+")" : "")
                       + "</html>";
            btn.setToolTipText(tip);
        }

        // === [INSERT] DB update (zove server) ===
    public KreirajNarudzbenicuKontroler(KreirajNarudzbenicuForma forma, List<Jelo> meniInitial) {
        this.f = forma;
        setMeni(meniInitial);

        for (int sto = 1; sto <= 8; sto++) {
            statusPoStolu.put(sto, StatusStola.SLOBODAN);
            stavkePoStolu.put(sto, new ArrayList<>());
        }

        bindButton(safe(() -> f.getBtnSto1()), 1);
        bindButton(safe(() -> f.getBtnSto2()), 2);
        bindButton(safe(() -> f.getBtnSto3()), 3);
        bindButton(safe(() -> f.getBtnSto4()), 4);
        bindButton(safe(() -> f.getBtnSto5()), 5);
        bindButton(safe(() -> f.getBtnSto6()), 6);
        bindButton(safe(() -> f.getBtnSto7()), 7);
        bindButton(safe(() -> f.getBtnSto8()), 8);

        osveziSveDugmice();
    }
    
        public int izvrsiNarudzbenicu(int sto, java.util.List<Model.StavkaNarudzbenice> stavke) throws Exception {
            if (stavke == null || stavke.isEmpty()) throw new Exception("Нема ставки за слање.");
            Model.Gost g = getGostZaSto(sto);
            if (g == null || g.getIdGosta() == null || g.getIdGosta() <= 0) throw new Exception("Није изабран гост.");

            Model.Narudzbenica nar = new Model.Narudzbenica();
            nar.setDatum(new java.sql.Timestamp(System.currentTimeMillis()));
            var k = Kordinator.Kordinator.getInstance().getUlogovani();
            if (k != null) nar.setIdKonobara(k.getIdKonobara());
            nar.setIdSto(sto);
            nar.setIdGosta(g.getIdGosta());
            nar.setStavke(new java.util.ArrayList<>(stavke));

            Object[] paket = new Object[]{ nar, nar.getStavke() };
            Komunikacija.getInstance().getPosiljalac()
                .posalji(new KomunikacijaZ.Zahtev(KomunikacijaZ.Operacije.KREIRAJ_NARUDZBENICU, paket));
            KomunikacijaZ.Odgovor odg = (KomunikacijaZ.Odgovor) Komunikacija.getInstance().getPrimalac().primi();
            Object res = (odg == null) ? null : odg.getOdgovor();
            if (!(res instanceof Number)) throw new Exception("Сервер није вратио ID.");

            int idNar = ((Number) res).intValue();
            narudzbenicaIdPoStolu.put(sto, idNar);
            setStatus(sto, StatusStola.ZAUZET);  // UI: zauzet sto
            return idNar;
        }
    
    public int kreirajNarudzbenicuZaSto(int sto, java.util.List<Model.StavkaNarudzbenice> stavke) throws Exception {
        // Validacije
        if (stavke == null || stavke.isEmpty()) throw new Exception("Нема ставki за слање.");
        Model.Gost g = getGostZaSto(sto);
        if (g == null || g.getIdGosta() == null || g.getIdGosta() <= 0) {
            throw new Exception("Није изабран гост за сто.");
        }

        // Napravi header
        Model.Narudzbenica nar = new Model.Narudzbenica();
        nar.setDatum(new java.sql.Timestamp(System.currentTimeMillis()));
        var k = Kordinator.Kordinator.getInstance().getUlogovani();
        if (k != null) nar.setIdKonobara(k.getIdKonobara());
        nar.setIdSto(sto);
        nar.setIdGosta(g.getIdGosta());
        nar.setStavke(new java.util.ArrayList<>(stavke));

        Object[] paket = new Object[]{ nar, nar.getStavke() };
        Komunikacija.getInstance().getPosiljalac()
                .posalji(new KomunikacijaZ.Zahtev(KomunikacijaZ.Operacije.KREIRAJ_NARUDZBENICU, paket));
        KomunikacijaZ.Odgovor odg = (KomunikacijaZ.Odgovor) Komunikacija.getInstance().getPrimalac().primi();

        Object res = (odg == null) ? null : odg.getOdgovor();
        if (!(res instanceof Number)) throw new Exception("Сервер није вратио ID наруџбенице.");

        int idNar = ((Number) res).intValue();
        narudzbenicaIdPoStolu.put(sto, idNar);
        // sto je zauzet
        setStatus(sto, StatusStola.ZAUZET);
        return idNar;
     }

    /** Izmeni postojeću narudžbenicu za sto — sve stavke se zamenjuju novim. */
        public void izmeniNarudzbenicu(int sto, java.util.List<Model.StavkaNarudzbenice> stavke) throws Exception {
            Integer idNar = narudzbenicaIdPoStolu.get(sto);
            if (idNar == null) throw new Exception("Прво 'Изврши' (наруџбеница није креирана).");
            if (stavke == null || stavke.isEmpty()) throw new Exception("Нема ставки.");

            Model.Narudzbenica n = new Model.Narudzbenica();
            n.setIdNarudzbenica(idNar);
            var k = Kordinator.Kordinator.getInstance().getUlogovani();
            if (k != null) n.setIdKonobara(k.getIdKonobara());
            n.setIdSto(sto);
            Model.Gost g = getGostZaSto(sto);
            if (g != null) n.setIdGosta(g.getIdGosta());
            n.setStavke(new java.util.ArrayList<>(stavke));

            Komunikacija.getInstance().getPosiljalac()
                .posalji(new KomunikacijaZ.Zahtev(KomunikacijaZ.Operacije.IZMENI_NARUDZBENICU, n));
            KomunikacijaZ.Odgovor odg = (KomunikacijaZ.Odgovor) Komunikacija.getInstance().getPrimalac().primi();
            Object body = (odg == null) ? null : odg.getOdgovor();
            if (body instanceof Exception e) throw e;
        }

    
        /** Označi narudžbenicu kao naplaćenu i oslobodi sto (čisti lokalno). */
            public void potvrdiNaplatu(int sto) throws Exception {
                Integer idNar = narudzbenicaIdPoStolu.get(sto);
                if (idNar == null) throw new Exception("Не постоји наруџбеница за наплату.");

                Model.Narudzbenica n = new Model.Narudzbenica();
                n.setIdNarudzbenica(idNar);
                n.setNaplacena(true);

                Komunikacija.getInstance().getPosiljalac()
                    .posalji(new KomunikacijaZ.Zahtev(KomunikacijaZ.Operacije.POTVRDI_NAPLACENU, n));
                KomunikacijaZ.Odgovor odg = (KomunikacijaZ.Odgovor) Komunikacija.getInstance().getPrimalac().primi();
                Object body = (odg == null) ? null : odg.getOdgovor();
                if (body instanceof Exception e) throw e;

                // Lokalno očisti sve za sto
                ocistiSto(sto);
                narudzbenicaIdPoStolu.remove(sto);
            }
        
    public void otvori() {
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    /** Ako kasnije učitaš meni sa servera, pozovi ovo. */
    public void setMeni(List<Jelo> noviMeni) {
        this.meni = (noviMeni == null) ? new ArrayList<>() : new ArrayList<>(noviMeni);
        jeloById.clear();
        for (Jelo j : this.meni) jeloById.put(j.getIdJelo(), j);
    }

    // =================== BIND dugmadi (levi klik = dijalog) ===================
    private void bindButton(JButton btn, int sto) {
        if (btn == null) return;

        btn.addActionListener(e -> otvoriDodavanjeZaSto(sto));

        // (opciono) desni klik – pregled stavki (mini dijalog)
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e)  { if (e.isPopupTrigger()) prikaziPregledZaSto(sto, btn); }
            @Override public void mouseReleased(MouseEvent e) { if (e.isPopupTrigger()) prikaziPregledZaSto(sto, btn); }
        });

        promeniStatusNaDugme(btn, statusPoStolu.get(sto), sto);
        osveziTooltip(btn, sto);
    }
    
    

    private void otvoriDodavanjeZaSto(int sto) {
        if (meni.isEmpty()) {
            JOptionPane.showMessageDialog(f, "Jelovnik je prazan. Učitaj jela pre dodavanja.");
            return;
        }

        List<StavkaNarudzbenice> listaStola = stavkePoStolu.get(sto);
        int pre = listaStola.size();

        IzborStavkeDijalog dlg = new IzborStavkeDijalog(f, sto, meni, listaStola, this);
        dlg.setVisible(true);

        // ako je dodata makar jedna stavka → sto je ZAUZET
        if (listaStola.size() > pre) {
            setStatus(sto, StatusStola.ZAUZET);
        }
        JButton b = dugmeZaSto(sto);
        if (b != null) {
            promeniStatusNaDugme(b, statusPoStolu.get(sto), sto);
            osveziTooltip(b, sto);
        }
    }

    /** Poziva se iz dijaloga na "Naplati". */
        public void ocistiSto(int sto) {
        java.util.List<StavkaNarudzbenice> l = stavkePoStolu.get(sto);
        if (l != null) l.clear();
        setStatus(sto, StatusStola.SLOBODAN);
        javax.swing.JButton b = dugmeZaSto(sto);
        if (b != null) {
            promeniStatusNaDugme(b, statusPoStolu.get(sto), sto);
            osveziTooltip(b, sto);
        }
        gostPoStolu.remove(sto);            // ← zaboravi vezanog gosta
        azurirajStoUBazi(sto, "SLOBODAN");  // ← DB update
    }

    private void setStatus(int sto, StatusStola status) {
        statusPoStolu.put(sto, status);
        JButton btn = dugmeZaSto(sto);
        if (btn != null) promeniStatusNaDugme(btn, status, sto);
    }

    private JButton dugmeZaSto(int sto) {
        try {
            return switch (sto) {
                case 1 -> f.getBtnSto1();
                case 2 -> f.getBtnSto2();
                case 3 -> f.getBtnSto3();
                case 4 -> f.getBtnSto4();
                case 5 -> f.getBtnSto5();
                case 6 -> f.getBtnSto6();
                case 7 -> f.getBtnSto7();
                case 8 -> f.getBtnSto8();
                default -> null;
            };
        } catch (Throwable t) { return null; }
    }

    private void promeniStatusNaDugme(JButton btn, StatusStola status, int sto) {
        if (btn == null) return;

        String bazni = btn.getText();
        if (bazni == null || bazni.isBlank()) bazni = "Sto " + sto;
        String bezSufiksa = bazni.replaceAll("\\s*–\\s*(Slobodan|Zauzet)$", "");
        btn.setText(bezSufiksa + " – " + (status == StatusStola.SLOBODAN ? "Slobodan" : "Zauzet"));

        Color bg = (status == StatusStola.SLOBODAN) ? new Color(0x2ECC71) : new Color(0xE74C3C);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.repaint();
    }

    

    
    private void osveziSveDugmice() {
    for (int sto = 1; sto <= 8; sto++) {
        JButton b = dugmeZaSto(sto);
        if (b != null) {
            StatusStola status = statusPoStolu.getOrDefault(sto, StatusStola.SLOBODAN);
            promeniStatusNaDugme(b, status, sto);
            osveziTooltip(b, sto);
        }
    }
   }

    // opcioni mini-pregled (desni klik)
    private void prikaziPregledZaSto(int sto, Component anchor) {
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(f), "Sto " + sto + " – pregled", Dialog.ModalityType.MODELESS);
        JTable table = new JTable(napraviModelZaSto(sto));
        d.add(new JScrollPane(table));
        d.setSize(520, 360);
        d.setLocationRelativeTo(anchor);
        d.setVisible(true);
    }
    private DefaultTableModel napraviModelZaSto(int sto) {
        String[] kolone = {"Šifra", "Naziv", "Količina", "Cena", "Iznos"};
        DefaultTableModel m = new DefaultTableModel(kolone, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (StavkaNarudzbenice s : stavkePoStolu.getOrDefault(sto, List.of())) {
            Jelo j = jeloById.get(s.getIdJelo());
            if (j != null) m.addRow(new Object[]{ j.getIdJelo(), j.getNaziv(), s.getKolicina(), j.getCena(), j.getCena()*s.getKolicina() });
        }
        return m;
    }

    private interface SupplierX<T> { T get() throws Exception; }
    private static <T> T safe(SupplierX<T> s) { try { return s.get(); } catch (Throwable t) { return null; } }

    public void otvoriKreirajNarudzbenicuFormu() {
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }  
        private void azurirajStoUBazi(int stoId, String status) {
        try {
            Sto s = new Sto();
            s.setIdSto(stoId);
            s.setStatus(status);

            // po tvojoj infrastrukturi: Posiljalac/Primalac + Odgovor.getOdgovor()
            Komunikacija.getInstance().getPosiljalac()
                .posalji(new Zahtev(Operacije.IZMENI_STO, s));
            Odgovor odg = (Odgovor) Komunikacija.getInstance().getPrimalac().primi();

            Object body = (odg == null) ? null : odg.getOdgovor();
            if (body instanceof Exception e) {
                System.err.println("[Sto DB Update] Greška sa servera: " + e.getMessage());
            }
        } catch (Exception ex) {
            System.err.println("[Sto DB Update] Neuspešno ažuriranje: " + ex.getMessage());
        }
    }
        
        
}    

