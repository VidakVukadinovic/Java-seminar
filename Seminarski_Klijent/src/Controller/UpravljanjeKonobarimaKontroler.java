/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Forme.UpravljanjeKonobarima;
import Komunikacija.Komunikacija;
import KomunikacijaZ.Odgovor;
import KomunikacijaZ.Operacije;
import KomunikacijaZ.Zahtev;
import Model.Konobar;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author vidak
 */
public class UpravljanjeKonobarimaKontroler {


    private final UpravljanjeKonobarima f;
    private List<Konobar> trenutnaLista = new ArrayList<>();

    private enum Mode { VIEW, CREATE, EDIT }
    private Mode mode = Mode.VIEW;

    public UpravljanjeKonobarimaKontroler(UpravljanjeKonobarima forma){
        this.f = forma;
        f.afterInit();
    }

    public void otvori(){
        wire();
        postaviMode(Mode.VIEW);
        ucitajSve();
        f.setVisible(true);
    }

    private void wire(){
        f.btnPretrazi.addActionListener(e -> pretrazi());
        f.btnOsvezi.addActionListener(e -> ucitajSve());
        f.btnNovi.addActionListener(e -> { ocistiPolja(); postaviMode(Mode.CREATE); });
        f.btnOtkazi.addActionListener(e -> { popuniIzSelekcije(); postaviMode(Mode.VIEW); });
        f.btnSacuvaj.addActionListener(e -> sacuvajNovog());
        f.btnIzmeni.addActionListener(e -> izmeniSelektovanog());
        f.btnObrisi.addActionListener(e -> obrisiSelektovanog());

        f.tblKonobari.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) { popuniIzSelekcije(); if (selektovan()!=null) postaviMode(Mode.EDIT); }
        });

        // prečice
        f.getRootPane().registerKeyboardAction(e -> f.btnNovi.doClick(),
                KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        f.getRootPane().registerKeyboardAction(e -> f.btnSacuvaj.doClick(),
                KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        f.getRootPane().registerKeyboardAction(e -> f.btnOsvezi.doClick(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        f.getRootPane().registerKeyboardAction(e -> f.btnObrisi.doClick(),
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void postaviMode(Mode m){
        this.mode = m;
        boolean view = m==Mode.VIEW, create = m==Mode.CREATE, edit = m==Mode.EDIT;

        f.btnNovi.setEnabled(view);
        f.btnSacuvaj.setEnabled(create);
        f.btnIzmeni.setEnabled(edit);
        f.btnObrisi.setEnabled(edit);
        f.btnOtkazi.setEnabled(!view);

        f.txtIme.setEnabled(create || edit);
        f.txtPrezime.setEnabled(create || edit);
        f.txtUsername.setEnabled(create || edit);
        f.txtLozinka.setEnabled(create || edit);
    }

    // ==== data ops ====

    private void ucitajSve(){
        try {
            posalji(Operacije.PRETRAZI_KONOBARE, null);  // vrati sve
            List<Konobar> lista = castList(primi());
            trenutnaLista = lista;
            napuniTabelu(lista);
            postaviMode(Mode.VIEW);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(f, "Greška pri učitavanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pretrazi(){
        try {
            String q = f.txtPretraga.getText().trim();
            if (q.isEmpty()) { ucitajSve(); return; }

            String esc = q.replace("'", "''");
            String where = "ime LIKE '%"+esc+"%' OR prezime LIKE '%"+esc+"%' OR korisnickoIme LIKE '%"+esc+"%'";

            posalji(Operacije.PRETRAZI_KONOBARE, where);
            List<Konobar> lista = castList(primi());
            trenutnaLista = lista;
            napuniTabelu(lista);
        } catch (Exception ex){
            JOptionPane.showMessageDialog(f, "Greška pri pretrazi: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

   private void sacuvajNovog(){
        try {
            Konobar k = procitajIzForme(null);
            validiraj(k, true);
            posalji(Operacije.KREIRAJ_KONOBARA, k);
            Object o = primi(); // null == OK, Number == vraćen ID
            if (o instanceof Number n) {
                JOptionPane.showMessageDialog(f, "Sistem je kreirao konobara. ID = " + n.intValue());
            } else {
                JOptionPane.showMessageDialog(f, "Sistem je kreirao konobara.");
            }
            ucitajSve();
        } catch (Exception ex){
            JOptionPane.showMessageDialog(f, "Greška pri čuvanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void izmeniSelektovanog(){
        try {
            Konobar sel = selektovan();
            if (sel == null) { JOptionPane.showMessageDialog(f, "Izaberite konobara u tabeli."); return; }
            Konobar k = procitajIzForme(sel.getIdKonobara());
            validiraj(k, false);

            posalji(Operacije.IZMENI_KONOBARA, k);
            primi(); // baciće ako je greška
            JOptionPane.showMessageDialog(f, "Sistem je zapamtio gosta.");
            ucitajSve();
        } catch (Exception ex){
            JOptionPane.showMessageDialog(f, "Greška pri izmeni: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void obrisiSelektovanog(){
        try {
            Konobar sel = selektovan();
            if (sel == null) { JOptionPane.showMessageDialog(f, "Izaberite konobara u tabeli."); return; }

            int opt = javax.swing.JOptionPane.showConfirmDialog(f,
                    "Obrisati konobara ID " + sel.getIdKonobara() + "?", "Potvrda",
                    javax.swing.JOptionPane.YES_NO_OPTION);
            if (opt != javax.swing.JOptionPane.YES_OPTION) return;

            posalji(Operacije.OBRISI_KONOBARA, sel);
            primi(); // ovde će pasti ako postoji FK veza
            JOptionPane.showMessageDialog(f, "Obrisano.");
            ucitajSve();
        } catch (Exception ex){
            JOptionPane.showMessageDialog(f, "Greška pri brisanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    // helperi

    private void napuniTabelu(List<Konobar> lista){
        DefaultTableModel dtm = (DefaultTableModel) f.tblKonobari.getModel();
        dtm.setRowCount(0);
        for (Konobar k : lista){
            dtm.addRow(new Object[]{k.getIdKonobara(), k.getIme(), k.getPrezime(), k.getKorisnickoIme()});
        }
    }

    private Konobar selektovan(){
        int viewRow = f.tblKonobari.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = f.tblKonobari.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= trenutnaLista.size()) return null;
        return trenutnaLista.get(modelRow);
    }

    private void popuniIzSelekcije(){
        Konobar k = selektovan();
        if (k == null) { ocistiPolja(); return; }
        f.txtID1.setText(String.valueOf(k.getIdKonobara()));
        f.txtIme.setText(nvl(k.getIme()));
        f.txtPrezime.setText(nvl(k.getPrezime()));
        f.txtUsername.setText(nvl(k.getKorisnickoIme()));
        f.txtLozinka.setText(nvl(k.getLozinka()));
    }

    private void ocistiPolja(){
        f.txtID1.setText("");
        f.txtIme.setText("");
        f.txtPrezime.setText("");
        f.txtUsername.setText("");
        f.txtLozinka.setText("");
    }

    private Konobar procitajIzForme(Integer idIfAny){
        Konobar k = new Konobar();
        if (idIfAny != null) k.setIdKonobara(idIfAny);
        k.setIme(f.txtIme.getText().trim());
        k.setPrezime(f.txtPrezime.getText().trim());
        k.setKorisnickoIme(f.txtUsername.getText().trim());
        k.setLozinka(new String(f.txtLozinka.getPassword()));
        return k;
    }

    private void validiraj(Konobar k, boolean create){
        if (k.getIme() == null || k.getIme().isBlank()) throw new IllegalArgumentException("Ime je obavezno.");
        if (k.getPrezime() == null || k.getPrezime().isBlank()) throw new IllegalArgumentException("Prezime je obavezno.");
        if (k.getKorisnickoIme() == null || k.getKorisnickoIme().isBlank()) throw new IllegalArgumentException("Korisničko ime je obavezno.");
        if (create && (k.getLozinka() == null || k.getLozinka().isBlank())) throw new IllegalArgumentException("Lozinka je obavezna.");
    }

    private void posalji(int operacija, Object payload) throws Exception {
            Komunikacija.getInstance().getPosiljalac().posalji(new Zahtev(operacija, payload));
        }
        private Object primi() throws Exception {
        Odgovor odg = (Odgovor) Komunikacija.getInstance().getPrimalac().primi();
        Object res = (odg == null) ? null : odg.getOdgovor();

        if (res instanceof Exception ex) {
            String msg = ex.getMessage();
            // lepša poruka za FK restrikciju
            if (msg != null && msg.toLowerCase().contains("foreign key")) {
                throw new RuntimeException("Zapis se koristi u drugim tabelama (npr. narudžbenice) – brisanje nije moguće.", ex);
            }
            // prosledi normalno
            throw (ex instanceof RuntimeException) ? (RuntimeException) ex : new RuntimeException(msg, ex);
        }
        return res; // null == uspeh na našem serveru
    }


    @SuppressWarnings("unchecked")
    private List<Konobar> castList(Object o){
        if (o instanceof List<?> l) {
            List<Konobar> out = new ArrayList<>();
            for (Object a : l) out.add((Konobar) a);
            return out;
        }
        return new ArrayList<>();
    }
    
    private String nvl(String s){
        return s == null ? "" : s ;
    }
    
}   

