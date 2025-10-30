/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.Jelo;
import Model.StavkaNarudzbenice;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author vidak
 */
public class StavkeTableModel extends AbstractTableModel {
    private final String[] kolone = {"Rb", "Naziv", "Cena", "Količina", "Iznos"};
    private List<StavkaNarudzbenice> data = new ArrayList<>();
    private final Map<Integer, Jelo> meniById = new HashMap<>(); // idJelo -> Jelo

    // Poveži aktuelni meni (zovi posle UCITAJ_JELA)
    public void setMeni(List<Jelo> meni) {
        meniById.clear();
        if (meni != null) for (Jelo j : meni) meniById.put(j.getIdJelo(), j);
        fireTableDataChanged();
    }

    public void setSource(List<StavkaNarudzbenice> src) {
        data = (src == null) ? new ArrayList<>() : src;
        fireTableDataChanged();
    }
    public List<StavkaNarudzbenice> getStavke() { return data; }

    // Dodavanje po stavci (s mora imati setIdJelo / setKolicina ranije pozvano)
    public void dodaj(StavkaNarudzbenice s) {
        if (s == null) return;
        int id = s.getIdJelo();
        // merge po idJelo
        for (var x : data) {
            if (x.getIdJelo() == id) {
                x.setKolicina(x.getKolicina() + Math.max(0, s.getKolicina()));
                fireTableDataChanged();
                return;
            }
        }
        s.setRb(data.size() + 1);
        data.add(s);
        fireTableDataChanged();
    }

    // Dodavanje direktno id/količina
    public void dodaj(int idJelo, int kolicina) {
        StavkaNarudzbenice s = new StavkaNarudzbenice();
        s.setIdJelo(idJelo);
        s.setKolicina(kolicina);
        dodaj(s);
    }

    public void ukloni(int row) {
        if (row < 0 || row >= data.size()) return;
        data.remove(row);
        for (int i = 0; i < data.size(); i++) data.get(i).setRb(i + 1);
        fireTableDataChanged();
    }

    public double ukupno() {
        double sum = 0;
        for (var s : data) sum += cenaZa(s.getIdJelo()) * s.getKolicina();
        return sum;
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return kolone.length; }
    @Override public String getColumnName(int c) { return kolone[c]; }

    @Override public Object getValueAt(int r, int c) {
        var s = data.get(r);
        var j = meniById.get(s.getIdJelo());
        return switch (c) {
            case 0 -> s.getRb();
            case 1 -> (j != null ? j.getNaziv() : ("#" + s.getIdJelo()));
            case 2 -> (j != null ? j.getCena() : 0.0);
            case 3 -> s.getKolicina();
            case 4 -> (j != null ? j.getCena() : 0.0) * s.getKolicina();
            default -> null;
        };
    }

    @Override public boolean isCellEditable(int r, int c) { return c == 3; }
    @Override public void setValueAt(Object val, int r, int c) {
        if (c != 3 || r < 0 || r >= data.size()) return;
        try {
            int k = Integer.parseInt(String.valueOf(val).trim());
            if (k < 0) k = 0;
            data.get(r).setKolicina(k);
            fireTableRowsUpdated(r, r);
        } catch (NumberFormatException ignored) {}
    }

    // --- helpers ---
    private double cenaZa(int idJelo) {
        Jelo j = meniById.get(idJelo);
        return (j == null ? 0.0 : j.getCena());
    }
}
