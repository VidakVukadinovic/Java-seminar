/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;

/**
 *
 * @author vidak
 */
public class StavkaNarudzbenice implements ApstraktniDomenskiObjekat {
    private int idNarudzbenica; // PK deo
    private int rb;             // PK deo
    private int kolicina;
    private int prodajnaCena;
    private int prodajnaVrednost;
    private int idJelo;         // FK

    public StavkaNarudzbenice() { }
    public StavkaNarudzbenice(int idNarudzbenica, int rb, int kolicina, int prodajnaCena, int prodajnaVrednost, int idJelo) {
        this.idNarudzbenica = idNarudzbenica; 
        this.rb = rb;
        this.kolicina = kolicina;
        this.prodajnaCena = prodajnaCena; 
        this.prodajnaVrednost = prodajnaVrednost; 
        this.idJelo = idJelo;
    }

    

    @Override public String vratiNazivTabele() {
        return "stavkaNarudzbenice"; 
    }
    @Override public List<ApstraktniDomenskiObjekat> vratiListu(ResultSet rs) throws Exception {
        List<ApstraktniDomenskiObjekat> out = new ArrayList<>(); 
        while (rs.next()) out.add(vratiObjekatIzRS(rs)); 
        return out;
    }
    @Override public String vratiKoloneZaUbacivanje() {
        return "(idNarudzbenica, rb, kolicina, prodajnaCena, prodajnaVrednost, idJelo)";
    }
    @Override public String vratiVrednostiZaUbacivanje() {
    // 1) obavezna polja (validacija)
    Integer idNar = getIdNarudzbenica();
    if (idNar == null) throw new IllegalStateException("idNarudzbenica je null");

    Integer rbVal = getRb();
    if (rbVal == null) throw new IllegalStateException("rb je null");

    // 2) kolicina null-safe
    Integer kolObj = getKolicina();
    int k = (kolObj == null || kolObj <= 0) ? 1 : kolObj.intValue();

    // 3) cena/vrednost null-safe (bez NPE pri unboxingu)
    Integer pcObj = getProdajnaCena();
    int cena = (pcObj == null || pcObj <= 0) ? 0 : pcObj.intValue();

    Integer pvObj = getProdajnaVrednost();
    int vred = (pvObj == null || pvObj <= 0)
            ? (cena > 0 ? k * cena : 0)
            : pvObj.intValue();
    Integer idjObj = getIdJelo();
    // 4) jelo/idJelo null-safe
    if (idjObj == null)
        throw new IllegalStateException("Jelo ili idJelo je null");
    int idJ = getIdJelo();

    // 5) generiši SQL vrednosti
    return String.format("(%d,%d,%d,%d,%d,%d)",
            idNar, rbVal, k, cena, vred, idJ);
}
    @Override public String vratiPrimarniKljuc() { 
        return "idNarudzbenica=" + idNarudzbenica + " AND rb=" + rb; 
    }
    @Override public ApstraktniDomenskiObjekat vratiObjekatIzRS(ResultSet rs) throws Exception {
        StavkaNarudzbenice s = new StavkaNarudzbenice();
        s.idNarudzbenica = rs.getInt("idNarudzbenica");
        s.rb = rs.getInt("rb");
        s.kolicina = rs.getInt("kolicina");
        s.prodajnaCena = rs.getInt("prodajnaCena");
        s.prodajnaVrednost = rs.getInt("prodajnaVrednost");
        s.idJelo = rs.getInt("idJelo");
        return s;
    }
    @Override public String vratiVrednostiZaIzmenu() {
        return String.format("kolicina=%d, prodajnaCena=%d, prodajnaVrednost=%d, idJelo=%d",
                kolicina, prodajnaCena, prodajnaVrednost, idJelo);
    }

    public int getIdNarudzbenica() {
        return idNarudzbenica;
    }

    public void setIdNarudzbenica(int idNarudzbenica) {
        this.idNarudzbenica = idNarudzbenica;
    }

    public int getRb() {
        return rb;
    }

    public void setRb(int rb) {
        this.rb = rb;
    }

    public int getKolicina() {
        return kolicina;
    }

    public void setKolicina(int kolicina) {
        this.kolicina = kolicina;
    }

    public int getProdajnaCena() {
        return prodajnaCena;
    }

    public void setProdajnaCena(int prodajnaCena) {
        this.prodajnaCena = prodajnaCena;
    }

    public int getProdajnaVrednost() {
        return prodajnaVrednost;
    }

    public void setProdajnaVrednost(int prodajnaVrednost) {
        this.prodajnaVrednost = prodajnaVrednost;
    }

    public int getIdJelo() {
        return idJelo;
    }

    public void setIdJelo(int idJelo) {
        this.idJelo = idJelo;
    }
}