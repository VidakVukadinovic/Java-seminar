/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Forme.UpravljanjeJelovnikom;
import Komunikacija.Komunikacija;
import KomunikacijaZ.Odgovor;
import KomunikacijaZ.Operacije;
import KomunikacijaZ.Zahtev;
import Model.Jelo;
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
public class UpravljanjeJelovnikomKontroler {

    private final UpravljanjeJelovnikom f;
    private enum Mode { VIEW, CREATE, EDIT }
    private Mode mode = Mode.VIEW;

    private List<Jelo> data = new ArrayList<>();

    public UpravljanjeJelovnikomKontroler(UpravljanjeJelovnikom forma) { 
        this.f = forma; 
        f.afterInit();
    }

    public void otvori() {
        wire();
        setMode(Mode.VIEW);
        ucitajSve();
        f.setVisible(true);
    }

    private void wire() {
        f.getBtnPretrazi().addActionListener(e -> pretrazi());
        f.getBtnOsvezi().addActionListener(e -> ucitajSve());
        f.getBtnNovo().addActionListener(e -> { ocisti(); setMode(Mode.CREATE); });
        f.getBtnOtkazi().addActionListener(e -> { popuniIzSelekcije(); setMode(Mode.VIEW); });
        f.getBtnSacuvaj().addActionListener(e -> sacuvajNovo());
        f.getBtnIzmeni().addActionListener(e -> izmeniSelektovano());
        f.getBtnObrisi().addActionListener(e -> obrisiSelektovano());

        f.getTblJelovnik().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) { popuniIzSelekcije(); if (selektovano()!=null) setMode(Mode.EDIT); }
        });

        // prečice
        f.getRootPane().registerKeyboardAction(e -> f.getBtnNovo().doClick(),
                KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        f.getRootPane().registerKeyboardAction(e -> f.getBtnSacuvaj().doClick(),
                KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        f.getRootPane().registerKeyboardAction(e -> f.getBtnOsvezi().doClick(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        f.getRootPane().registerKeyboardAction(e -> f.getBtnObrisi().doClick(),
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void setMode(Mode m) {
        mode = m;
        boolean view = m==Mode.VIEW, create = m==Mode.CREATE, edit = m==Mode.EDIT;

        f.getBtnNovo().setEnabled(view);
        f.getBtnSacuvaj().setEnabled(create);
        f.getBtnIzmeni().setEnabled(edit);
        f.getBtnObrisi().setEnabled(edit);
        f.getBtnOtkazi().setEnabled(!view);

        boolean fields = create || edit;
        f.getTxtNaziv().setEnabled(fields);
        f.getTxtCena().setEnabled(fields);
        f.getTxtID().setEnabled(false);
    }

    /* ================= data ops ================= */

    private void ucitajSve() {
        try {
            posalji(Operacije.PRETRAZI_JELA, null); // null => vrati sve
            List<Jelo> lista = castList(primi());
            data = lista;
            napuniTabelu(lista);
            setMode(Mode.VIEW);
        } catch (Exception ex) {
            greska("Greška pri učitavanju: " + ex.getMessage());
        }
    }

    private void pretrazi() {
        try {
            String q = f.getTxtPretraga().getText().trim();
            if (q.isEmpty()) { ucitajSve(); return; }

            String esc = q.replace("'", "''");
            String where = "naziv LIKE '%"+esc+"%'";
            try {
                int c = Integer.parseInt(q);
                where = "(" + where + ") OR cena = " + c;
            } catch (NumberFormatException ignore) {}

            posalji(Operacije.PRETRAZI_JELA, where);
            List<Jelo> lista = castList(primi());
            data = lista;
            napuniTabelu(lista);
        } catch (Exception ex) {
            greska("Greška pri pretrazi: " + ex.getMessage());
        }
    }

    private void sacuvajNovo() {
        try {
            Jelo j = procitajIzForme(null);
            validiraj(j, true);
            posalji(Operacije.KREIRAJ_JELO, j);
            Object o = primi(); // null == OK, Number == ID
            if (o instanceof Number n) info("Sačuvano. ID=" + n.intValue());
            else info("Sačuvano.");
            ucitajSve();
        } catch (Exception ex) {
            greska("Greška pri čuvanju: " + ex.getMessage());
        }
    }

    private void izmeniSelektovano() {
        try {
            Jelo sel = selektovano();
            if (sel == null) { info("Izaberi stavku u tabeli."); return; }
            Jelo j = procitajIzForme(sel.getIdJelo());
            validiraj(j, false);
            posalji(Operacije.IZMENI_JELO, j);
            primi(); // baciće ako je greška
            info("Izmenjeno.");
            ucitajSve();
        } catch (Exception ex) {
            greska("Greška pri izmeni: " + ex.getMessage());
        }
    }

    private void obrisiSelektovano() {
        try {
            Jelo sel = selektovano();
            if (sel == null) { info("Izaberi stavku u tabeli."); return; }
            int opt = JOptionPane.showConfirmDialog(f,
                    "Obrisati jelo ID " + sel.getIdJelo() + "?", "Potvrda",
                    JOptionPane.YES_NO_OPTION);
            if (opt != JOptionPane.YES_OPTION) return;

            posalji(Operacije.OBRISI_JELO, sel);
            primi(); // ako postoji FK (stavke narudžbenice), ovde će baciti Exception
            info("Obrisano.");
            ucitajSve();
        } catch (Exception ex) {
            String msg = ex.getMessage();
            if (msg != null && msg.toLowerCase().contains("foreign key")) {
                greska("Stavka je povezana sa drugim tabelama (npr. stavke narudžbenice) – brisanje nije moguće.");
            } else {
                greska("Greška pri brisanju: " + msg);
            }
        }
    }

    /* ================= helpers ================= */

    private void napuniTabelu(List<Jelo> lista) {
        DefaultTableModel dtm = (DefaultTableModel) f.getTblJelovnik().getModel();
        dtm.setRowCount(0);
        for (Jelo j : lista) {
            dtm.addRow(new Object[]{ j.getIdJelo(), j.getNaziv(), j.getCena() });
        }
    }

    private Jelo selektovano() {
        int viewRow = f.getTblJelovnik().getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = f.getTblJelovnik().convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= data.size()) return null;
        return data.get(modelRow);
    }

    private void popuniIzSelekcije() {
        Jelo j = selektovano();
        if (j == null) { ocisti(); return; }
        f.getTxtID().setText(String.valueOf(j.getIdJelo()));
        f.getTxtNaziv().setText(nvl(j.getNaziv()));
        f.getTxtCena().setText(String.valueOf(j.getCena()));
    }

    private void ocisti() {
        f.getTxtID().setText("");
        f.getTxtNaziv().setText("");
        f.getTxtCena().setText("");
    }

    private Jelo procitajIzForme(Integer idIfAny) {
        Jelo j = new Jelo();
        if (idIfAny != null) j.setIdJelo(idIfAny);
        j.setNaziv(f.getTxtNaziv().getText().trim());
        j.setCena(parseCena(f.getTxtCena().getText()));
        return j;
    }

    private int parseCena(String s) {
        try {
            int c = Integer.parseInt(s.trim());
            if (c < 0) throw new NumberFormatException();
            return c;
        } catch (Exception e) {
            throw new IllegalArgumentException("Cena mora biti ceo broj ≥ 0.");
        }
    }

    private void validiraj(Jelo j, boolean create) {
        if (j.getNaziv()==null || j.getNaziv().isBlank()) throw new IllegalArgumentException("Naziv je obavezan.");
        // cena je već proverena u parseCena
    }

    private void posalji(int op, Object param) throws Exception {
        Komunikacija.getInstance().getPosiljalac().posalji(new Zahtev(op, param));
    }

    private Object primi() throws Exception {
        Odgovor odg = (Odgovor) Komunikacija.getInstance().getPrimalac().primi();
        Object res = (odg == null) ? null : odg.getOdgovor();
        if (res instanceof Exception ex) {
            throw (ex instanceof RuntimeException) ? (RuntimeException) ex
                    : new RuntimeException(ex.getMessage(), ex);
        }
        return res; // null == success
    }

    @SuppressWarnings("unchecked")
    private List<Jelo> castList(Object o) {
        if (o instanceof List<?> l) {
            List<Jelo> out = new ArrayList<>(l.size());
            for (Object it : l) out.add((Jelo) it);
            return out;
        }
        return new ArrayList<>();
    }

    private void info(String m){ JOptionPane.showMessageDialog(f, m); }
    private void greska(String m){ JOptionPane.showMessageDialog(f, m, "Greška", JOptionPane.ERROR_MESSAGE); }
    private String nvl(String s){ return s==null? "" : s; }
}
