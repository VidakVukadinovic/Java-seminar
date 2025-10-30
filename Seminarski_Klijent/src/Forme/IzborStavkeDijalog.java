/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package Forme;

import Controller.KreirajNarudzbenicuKontroler;
import Komunikacija.Komunikacija;
import KomunikacijaZ.Odgovor;
import KomunikacijaZ.Operacije;
import KomunikacijaZ.Zahtev;
import Kordinator.Kordinator;
import Model.Gost;
import Model.Jelo;
import Model.Konobar;
import Model.Narudzbenica;
import Model.StavkaNarudzbenice;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Window;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 *
 * @author vidak
 */




public class IzborStavkeDijalog extends javax.swing.JDialog {

    
    
    
    // Polja (logika)
    private int sto;
    private java.util.List<Jelo> meni = new ArrayList<>();
    /** Živa lista stavki za ovaj sto (referenca iz kontrolera) */
    private java.util.List<StavkaNarudzbenice> stavkeRef = new ArrayList<>();
    private KreirajNarudzbenicuKontroler ctrl;
    /** lookup: idJelo -> Jelo (zbog naziva/cene u desnoj tabeli) */
    private final Map<Integer, Jelo> jeloById = new HashMap<>();
    private DefaultTableModel meniModel;
    private DefaultTableModel stavkeModel;
    private Gost gostSto;
    /**
     * Creates new form IzborStavkeDialog
     */
    public IzborStavkeDijalog(Window owner,
                              int sto,
                              java.util.List<Jelo> meni,
                              java.util.List<StavkaNarudzbenice> stavkeZaSto,
                              KreirajNarudzbenicuKontroler ctrl) {
        super(owner, "Sto " + sto + " – izbor stavke", ModalityType.APPLICATION_MODAL);
        this.meni = (meni == null) ? java.util.Collections.emptyList() : meni;
        initComponents();          // -> kreira UI
        this.sto = sto;
        setLocationRelativeTo(owner);
        if (meni != null) this.meni = new ArrayList<>(meni);
        if (stavkeZaSto != null) this.stavkeRef = stavkeZaSto;
        this.ctrl = ctrl;
        if (ctrl != null) {
        Model.Gost zapamcen = ctrl.getGostZaSto(sto);
        if (zapamcen != null) {
            gostSto = zapamcen;
            if (btnDodajGosta != null) {
                btnDodajGosta.setText("Gost: " + zapamcen.getIme() + " " + zapamcen.getPrezime());
                btnDodajGosta.setToolTipText("ID: " + zapamcen.getIdGosta() + ", Sto: " + zapamcen.getIdSto());
            }
        }
    }
        afterInit();
        
    }
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    
    
    
        private void afterInit() {
        setLocationRelativeTo(getOwner());

        // mapiranje jela po id-ju
        jeloById.clear();
        for (Jelo j : meni) jeloById.put(j.getIdJelo(), j);

        // polja zaglavlja
        if (txtSto != null && sto == 1 ) txtSto.setText("D1");
        if (txtSto != null && sto == 2 ) txtSto.setText("D2");
        if (txtSto != null && sto == 3 ) txtSto.setText("D3");
        if (txtSto != null && sto == 4 ) txtSto.setText("S1");
        if (txtSto != null && sto == 5 ) txtSto.setText("S2");
        if (txtSto != null && sto == 6 ) txtSto.setText("S3");
        if (txtSto != null && sto == 7 ) txtSto.setText("L1");
        if (txtSto != null && sto == 8 ) txtSto.setText("L2");


        // Desna tabela: MENI 
        meniModel = new DefaultTableModel(new Object[]{"Šifra","Naziv","Cena"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable1.setModel(meniModel);
        for (Jelo j : meni) {
            meniModel.addRow(new Object[]{ j.getIdJelo(), j.getNaziv(), j.getCena() });
        }
        // klik na desnoj tabeli popunjava detalje levo
        JTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = JTable1.getSelectedRow();
                if (row >= 0) {
                    int id = (int) meniModel.getValueAt(row, 0);
                    Jelo j = jeloById.get(id);
                    if (j != null) {
                        if (txtNaziv != null)   txtNaziv.setText(j.getNaziv());
                        if (txtCena != null)    txtCena.setText(String.valueOf(j.getCena()));
                        if (txtKolicina != null) txtKolicina.setText("1");
                        osveziIznos();
                    }
                }
            }
        });
        // txtKolicina -> ažuriraj iznos
        if (txtKolicina != null) {
            txtKolicina.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { osveziIznos(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { osveziIznos(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { osveziIznos(); }
            });
        }

        // Leva tabela: STAVKE 
        stavkeModel = new DefaultTableModel(new Object[]{"Šifra","Naziv","Količina","Cena","Iznos"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblStavke.setModel(stavkeModel);
        osveziTabeluStavki();
        osveziUkupno();

        // Dugmad 
        if (btnDodaj != null)   btnDodaj.addActionListener(e -> onDodaj());
        if (btnUkloni != null)  btnUkloni.addActionListener(e -> onUkloni());
        if (btnNaplati != null) btnNaplati.addActionListener(e -> onNaplati());
        if (btnOtkazi != null)  btnOtkazi.addActionListener(e -> dispose());
        
         final javax.swing.table.TableRowSorter<DefaultTableModel> sorter =
        new javax.swing.table.TableRowSorter<>(meniModel);
        JTable1.setRowSorter(sorter);

        txtPretraga.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void apply() {
                String q = txtPretraga.getText().trim();
                if (q.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(javax.swing.RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(q), 1)); // 1 = kolona "Naziv"
                }
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { apply(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { apply(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { apply(); }
        });
        }
    // AKCIJE 

    private void onDodaj() {
        boolean bioPrazan = stavkeRef.isEmpty();

        int row = JTable1.getSelectedRow();
    if (row < 0) { JOptionPane.showMessageDialog(this, "Izaberi stavku iz menija desno."); return; }

    int modelRow = JTable1.convertRowIndexToModel(row);
    int idJelo = (int) meniModel.getValueAt(modelRow, 0);

    int kolicina = 1;
    try { kolicina = Integer.parseInt(txtKolicina.getText().trim()); } catch (Exception ignore) {}
    if (kolicina <= 0) { JOptionPane.showMessageDialog(this, "Količina mora biti > 0."); return; }

    boolean merged = false;
    for (StavkaNarudzbenice s : stavkeRef) {
        if (s.getIdJelo() == idJelo) { s.setKolicina(s.getKolicina() + kolicina); merged = true; break; }
    }
    if (!merged) {
        StavkaNarudzbenice nova = new StavkaNarudzbenice();
        nova.setIdJelo(idJelo);
        nova.setKolicina(kolicina);
        stavkeRef.add(nova);
    }

    // NOVO: na prvu stavku sto postaje ZAUZET i u UI i u bazi
    if (bioPrazan && ctrl != null) {
        ctrl.zauzmiSto(sto);
    }

    osveziTabeluStavki();
    osveziUkupno();
    if (txtKolicina != null) txtKolicina.setText("1");
    }

    private void onUkloni() {
        int row = tblStavke.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Izaberi stavku (desno) koju želiš da ukloniš.");
            return;
        }
        int id = (int) stavkeModel.getValueAt(row, 0);
        for (Iterator<StavkaNarudzbenice> it = stavkeRef.iterator(); it.hasNext();) {
            StavkaNarudzbenice s = it.next();
            if (s.getIdJelo() == id) { it.remove(); break; }
        }
        osveziTabeluStavki();
        osveziUkupno();
    }

    /** Naplata: šalje serveru Narudzbenica + stavke; posle uspeha prazni sto i zatvara dijalog */
            private void onNaplati() {
                double ukupno = izracunajUkupno();
                if (stavkeRef.isEmpty()) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Систем не може да креира наруџбеницу.");
                    return;
                }
                int opt = javax.swing.JOptionPane.showConfirmDialog(
                        this,
                        String.format("Ukupno za naplatu: %.2f\nSačuvati izmene i naplatiti sto %d?", ukupno, sto),
                        "Naplata",
                        javax.swing.JOptionPane.YES_NO_OPTION
                );
                if (opt != javax.swing.JOptionPane.YES_OPTION) return;

                try {
                    // Gost (mora da postoji — isti uslov kao ranije)
                    if (gostSto == null && ctrl != null) {
                        gostSto = ctrl.getGostZaSto(sto);
                    }
                    if (gostSto == null || gostSto.getIdGosta() == null || gostSto.getIdGosta() <= 0) {
                        javax.swing.JOptionPane.showMessageDialog(this, "Морате прво додати госта за сто.");
                        return;
                    }

                    // Ako nema ID-a narudžbenice za sto -> prvo kreiraj
                    Integer idNar = (ctrl == null) ? null : ctrl.getNarudzbenicaIdZaSto(sto);
                    if (idNar == null) {
                        ctrl.kreirajNarudzbenicuZaSto(sto, stavkeRef);
                    } else {
                        // postoji, pa je pre naplate ažuriramo (obriši/upiši stavke)
                        ctrl.izmeniNarudzbenicu(sto, stavkeRef);
                    }

                    // Sad označi kao naplaćenu
                    ctrl.potvrdiNaplatu(sto);

                    javax.swing.JOptionPane.showMessageDialog(this, "Naplata uspešna. Sto je oslobođen.");
                    dispose(); // zatvori dijalog

                } catch (Exception ex) {
                    ex.printStackTrace();
                    javax.swing.JOptionPane.showMessageDialog(this, "Greška pri naplati: " + ex.getMessage());
                }
            }

    // HELPERI 

    private void osveziTabeluStavki() {
        while (stavkeModel.getRowCount() > 0) stavkeModel.removeRow(0);
        for (StavkaNarudzbenice s : stavkeRef) {
            Jelo j = jeloById.get(s.getIdJelo());
            if (j == null) continue;
            double iznos = j.getCena() * s.getKolicina();
            stavkeModel.addRow(new Object[]{
                    j.getIdJelo(), j.getNaziv(), s.getKolicina(), j.getCena(), iznos
            });
        }
    }

    private void osveziUkupno() {
        double sum = izracunajUkupno();
        if (txtUkupno != null) txtUkupno.setText(String.format("%.2f", sum));
    }

    private double izracunajUkupno() {
        double sum = 0.0;
        for (StavkaNarudzbenice s : stavkeRef) {
            Jelo j = jeloById.get(s.getIdJelo());
            if (j != null) sum += j.getCena() * s.getKolicina();
        }
        return sum;
    }
    private void onDodajGosta() {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
        UnesiGosta dlg = new UnesiGosta(
            (w instanceof java.awt.Frame) ? (java.awt.Frame) w : null,
            true,
            this.sto                 // parent sto prosleđujemo dijalogu
        );
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);

        Model.Gost g = dlg.getSelektovaniGost();
        if (g != null) {
            gostSto = g; // <<< zapamti izabranog/kreiranog gosta
            btnDodajGosta.setText("Gost: " + g.getIme() + " " + g.getPrezime());
            btnDodajGosta.setToolTipText("ID: " + g.getIdGosta() + ", Sto: " + g.getIdSto());
        }
    }

    private void osveziIznos() {
        try {
            double cena = Double.parseDouble(emptyAsZero(txtCena));
            int kol     = Integer.parseInt(emptyAsZero(txtKolicina));
            if (txtIznos != null) txtIznos.setText(String.valueOf(cena * kol));
        } catch (Exception ignore) { /* ok dok korisnik kuca */ }
    }

    private static String emptyAsZero(JTextField tf) {
        if (tf == null) return "0";
        String s = tf.getText();
        return (s == null || s.isBlank()) ? "0" : s.trim();
    }
    private static String safeText(JTextField tf, String def) {
        if (tf == null) return def;
        String s = tf.getText();
        return (s == null) ? def : s.trim();
    }
    

    // utili 
    private static int parseI(String s, int def){ try { return Integer.parseInt(s.trim()); } catch(Exception e){ return def; } }
    private static double parseD(Object o){ try { return Double.parseDouble(String.valueOf(o)); } catch(Exception e){ return 0.0; } }
    private static DocumentListener dl(Runnable r){
        return new DocumentListener() {
            public void insertUpdate(DocumentEvent e){ r.run(); }
            public void removeUpdate(DocumentEvent e){ r.run(); }
            public void changedUpdate(DocumentEvent e){ r.run(); }
        };
    }
    private static void onlyDigits(JTextField tf){
        ((AbstractDocument) tf.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override public void insertString(FilterBypass fb, int o, String s, AttributeSet a) throws BadLocationException {
                if (s != null && s.chars().allMatch(Character::isDigit)) super.insertString(fb, o, s, a);
            }
            @Override public void replace(FilterBypass fb, int o, int l, String s, AttributeSet a) throws BadLocationException {
                if (s == null || s.chars().allMatch(Character::isDigit)) super.replace(fb, o, l, s, a);
            }
        });
        
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        JTable1 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        txtSto = new javax.swing.JTextField();
        txtPretraga = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtNaziv = new javax.swing.JTextField();
        txtCena = new javax.swing.JTextField();
        txtKolicina = new javax.swing.JTextField();
        txtIznos = new javax.swing.JTextField();
        btnDodaj = new javax.swing.JButton();
        btnOtkazi = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblStavke = new javax.swing.JTable();
        btnNaplati = new javax.swing.JButton();
        btnUkloni = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        txtUkupno = new javax.swing.JTextField();
        btnDodajGosta = new javax.swing.JButton();
        btnIzmeni = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(JTable1);

        jLabel1.setText("Sto");

        jLabel2.setText("Pretraga");

        jLabel3.setText("Detalji");

        jLabel4.setText("Naziv");

        jLabel5.setText("Cena");

        jLabel6.setText("Kolicina");

        jLabel7.setText("Iznos");

        jLabel8.setText("Lista jela/pica");

        btnDodaj.setText("Dodaj");

        btnOtkazi.setText("Zavrsi");
        btnOtkazi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOtkaziActionPerformed(evt);
            }
        });

        tblStavke.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblStavke);

        btnNaplati.setText("Naplati");
        btnNaplati.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNaplatiActionPerformed(evt);
            }
        });

        btnUkloni.setText("Ukloni");

        jLabel9.setText("Ukupan iznos");

        btnDodajGosta.setText("Dodaj gosta");
        btnDodajGosta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDodajGostaActionPerformed(evt);
            }
        });

        btnIzmeni.setText("Izmeni");
        btnIzmeni.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIzmeniActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSto, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(btnDodajGosta, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 91, Short.MAX_VALUE)
                                .addGap(240, 240, 240))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel9)
                                        .addGap(18, 18, 18)
                                        .addComponent(txtUkupno, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(txtCena, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(txtKolicina, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(txtPretraga, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                    .addGap(29, 29, 29)
                                                    .addComponent(txtNaziv, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(52, 52, 52)
                                                .addComponent(txtIznos, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addComponent(btnDodaj, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUkloni, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnOtkazi, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnIzmeni, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(btnNaplati, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(29, 29, 29))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addComponent(jLabel8)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnNaplati, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(btnIzmeni, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnDodajGosta, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnDodaj, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnUkloni, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnOtkazi, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtSto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtPretraga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(27, 27, 27)
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel4)
                                    .addComponent(txtNaziv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txtCena, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel5))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel6)
                                    .addComponent(txtKolicina, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(9, 9, 9)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel7)
                                    .addComponent(txtIznos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel9)
                                    .addComponent(txtUkupno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 296, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDodajGostaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDodajGostaActionPerformed
        java.awt.Window win = SwingUtilities.getWindowAncestor(this);
        UnesiGosta ug = new UnesiGosta(
            (win instanceof java.awt.Frame) ? (java.awt.Frame) win : null,
            true,
            this.sto
        );
        ug.setLocationRelativeTo(this);
        ug.setVisible(true);

        Model.Gost g = ug.getSelektovaniGost();
        if (g != null) {
            gostSto = g;
            btnDodajGosta.setText("Gost: " + g.getIme() + " " + g.getPrezime());
            btnDodajGosta.setToolTipText("ID: " + g.getIdGosta() + ", Sto: " + g.getIdSto());
        }
        gostSto = g;
        btnDodajGosta.setText("Gost: " + g.getIme() + " " + g.getPrezime());
        btnDodajGosta.setToolTipText("ID: " + g.getIdGosta() + ", Sto: " + g.getIdSto());
        if (ctrl != null) ctrl.postaviGostaZaSto(sto, g);
        
        
    }//GEN-LAST:event_btnDodajGostaActionPerformed

    private void btnOtkaziActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOtkaziActionPerformed
        
        try {
            if (stavkeRef.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Nema stavki.");
                return;
            }
            Integer postojeci = ctrl.getNarudzbenicaIdZaSto(sto);
            if (postojeci != null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Narudzbenica vec postoji. Koristi dugme 'Izmeni'.");
                return;
            }
            int id = ctrl.izvrsiNarudzbenicu(sto, stavkeRef);
            javax.swing.JOptionPane.showMessageDialog(this, "Sacuvano. ID = " + id);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Greska: " + ex.getMessage());
        }

    }//GEN-LAST:event_btnOtkaziActionPerformed

    private void btnIzmeniActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIzmeniActionPerformed

        try {
            if (stavkeRef.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Nema stavki.");
                return;
            }
            Integer idNar = ctrl.getNarudzbenicaIdZaSto(sto);
            if (idNar == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Prvo 'Izvrsi' da kreiras narudzbinu.");
                return;
            }
            ctrl.izmeniNarudzbenicu(sto, stavkeRef);
            javax.swing.JOptionPane.showMessageDialog(this, "Izmene su sacuvane.");
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Greska: " + ex.getMessage());
        }

    }//GEN-LAST:event_btnIzmeniActionPerformed
    private volatile boolean naplataInProgress = false;

    private void btnNaplatiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNaplatiActionPerformed

        if (naplataInProgress) return;      // spreči reulazak
            naplataInProgress = true;
            btnNaplati.setEnabled(false);
            try {
                Integer idNar = ctrl.getNarudzbenicaIdZaSto(sto);
                if (idNar == null) {
                    return;
                }
                if (stavkeRef.isEmpty()) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Nema stavki za naplatu.");
                    return;
                }
                
                int opt = javax.swing.JOptionPane.showConfirmDialog(
                        this,
                        String.format("Ukupno: %.2f\nPotvrditi naplatu i osloboditi sto %d?", izracunajUkupno(), sto),
                        "Potvrdi", javax.swing.JOptionPane.YES_NO_OPTION
                );
                if (opt != javax.swing.JOptionPane.YES_OPTION) return;
                // server poziv
                ctrl.potvrdiNaplatu(sto);  // → update naplacena=1 + ocistiSto(sto)

                javax.swing.JOptionPane.showMessageDialog(this, "Naplata uspesna. Sto je slobodan.");
                dispose(); // zatvaranje prozora (posle uspeha)

            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Greska: " + ex.getMessage());
            } finally {
                naplataInProgress = false;
                if (isDisplayable()) { // prozor još postoji
                    btnNaplati.setEnabled(true);
                }
            }

    }//GEN-LAST:event_btnNaplatiActionPerformed
//    //private void osveziTooltip(JButton btn, int sto) {
//        List<StavkaNarudzbenice> lista = stavkePoStolu.getOrDefault(sto, List.of());
//        if (lista.isEmpty()) {
//            btn.setToolTipText("Sto " + sto + " – nema stavki.");
//            return;
//        }
//        StringBuilder sb = new StringBuilder("<html><body style='font-family:monospace;'>");
//        sb.append("Sto ").append(sto).append("<br/>");
//        double sum = 0.0;
//        for (StavkaNarudzbenice s : lista) {
//            Jelo j = jeloById.get(s.getIdJelo());
//            if (j == null) continue;
//            double iznos = j.getCena() * s.getKolicina();
//            sum += iznos;
//            sb.append(String.format("%s x%d — %.2f<br/>", j.getNaziv(), s.getKolicina(), iznos));
//        }
//        sb.append(String.format("<b>Ukupno: %.2f</b>", sum));
//        sb.append("</body></html>");
//        btn.setToolTipText(sb.toString());
//    }
    /**
     * @param args the command line arguments
     */
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable JTable1;
    private javax.swing.JButton btnDodaj;
    private javax.swing.JButton btnDodajGosta;
    private javax.swing.JButton btnIzmeni;
    private javax.swing.JButton btnNaplati;
    private javax.swing.JButton btnOtkazi;
    private javax.swing.JButton btnUkloni;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblStavke;
    private javax.swing.JTextField txtCena;
    private javax.swing.JTextField txtIznos;
    private javax.swing.JTextField txtKolicina;
    private javax.swing.JTextField txtNaziv;
    private javax.swing.JTextField txtPretraga;
    private javax.swing.JTextField txtSto;
    private javax.swing.JTextField txtUkupno;
    // End of variables declaration//GEN-END:variables
}
