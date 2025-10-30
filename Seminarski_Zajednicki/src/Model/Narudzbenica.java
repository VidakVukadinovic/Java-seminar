/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.sql.Timestamp;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author vidak
 */

    public class Narudzbenica implements ApstraktniDomenskiObjekat {
    private int idNarudzbenica;
    private Timestamp datum;   // puni se iz DB: NOW()
    private int ukupanIznos;   // suma stavki
    private int idKonobara;    // FK
    private Integer idGosta;       // FK
    private Integer idSto;     // FK (može NULL)
    private boolean naplacena;

    // lista stavki u modelu (radi formi i transakcije)
    private List<StavkaNarudzbenice> stavke = new ArrayList<>();

    public Narudzbenica() { }

    public Narudzbenica(int idNarudzbenica, Timestamp datum, int ukupanIznos, int idKonobara, Integer idGosta, Integer idSto, boolean naplacena) {
        this.idNarudzbenica = idNarudzbenica;
        this.datum = datum;
        this.ukupanIznos = ukupanIznos;
        this.idKonobara = idKonobara;
        this.idGosta = idGosta;
        this.idSto = idSto;
        this.naplacena = naplacena;
    }
    
    

    public int getIdNarudzbenica() { 
        return idNarudzbenica; 
    }
    public void setIdNarudzbenica(int idNarudzbenica) {
        this.idNarudzbenica = idNarudzbenica; 
    }
    public Timestamp getDatum() { 
        return datum; 
    }
    public void setDatum(Timestamp datum) { 
        this.datum = datum;
    
    }
    public int getUkupanIznos() {
        return ukupanIznos; 
    }
    public void setUkupanIznos(int ukupanIznos) { 
        this.ukupanIznos = ukupanIznos; }
    public int getIdKonobara() { 
        return idKonobara; 
    }
    public void setIdKonobara(int idKonobara) { 
        this.idKonobara = idKonobara; 
    }
    public Integer getIdGosta() { 
        return idGosta;
    }
    public void setIdGosta(Integer idGosta) { 
        this.idGosta = idGosta; 
    }
    public Integer getIdSto() {
        return idSto; 
    }
    public void setIdSto(Integer idSto) {
        this.idSto = idSto; 
    }

    public List<StavkaNarudzbenice> getStavke() {
        return stavke; 
    }
    public void setStavke(List<StavkaNarudzbenice> stavke) { 
        
        this.stavke = stavke;
    }

    public void preracunajUkupanIznos() {
        int sum = 0;
        for (StavkaNarudzbenice s : stavke) sum += s.getProdajnaVrednost();
        this.ukupanIznos = sum;
    }

    @Override public String vratiNazivTabele() { return "Narudzbenica"; }
    @Override public List<ApstraktniDomenskiObjekat> vratiListu(ResultSet rs) throws Exception {
        List<ApstraktniDomenskiObjekat> out = new ArrayList<>(); 
        while (rs.next()) out.add(vratiObjekatIzRS(rs)); 
        return out;
    }
    @Override public String vratiKoloneZaUbacivanje() {
    // ostaje isto po tvom potpisu
    return "(datum, ukupanIznos, idKonobara, idGosta, idSto, naplacena)";
}

        @Override
        public String vratiVrednostiZaUbacivanje() {
            String datumSql = "DEFAULT";   // prepusti bazi
            String iznosSql = "DEFAULT";   // prepusti bazi

            String konobarSql = String.valueOf(idKonobara);

            // KLJUČNO: ako je null -> DEFAULT (što će u bazi postati 1)
            String gostSql = (idGosta == null) ? "DEFAULT" : idGosta.toString();

            // idSto sme da bude NULL
            String stoSql = (idSto == null) ? "NULL" : idSto.toString();

            return "(" + datumSql + ", " + iznosSql + ", " + konobarSql + ", " + gostSql + ", " + stoSql + ")";
        }
    @Override public String vratiPrimarniKljuc() { return "idNarudzbenica = " + idNarudzbenica; }
    @Override public ApstraktniDomenskiObjekat vratiObjekatIzRS(ResultSet rs) throws Exception {
        Narudzbenica n = new Narudzbenica();
        n.idNarudzbenica = rs.getInt("idNarudzbenica");
        n.datum = rs.getTimestamp("datum");
        n.ukupanIznos = rs.getInt("ukupanIznos");
        n.idKonobara = rs.getInt("idKonobara");
        n.idGosta = rs.getInt("idGosta");
        n.naplacena = rs.getBoolean("naplacena");
        Object stoObj = rs.getObject("idSto");
        n.idSto = (stoObj == null) ? null : ((Number) stoObj).intValue();
        return n;
    }
    @Override public String vratiVrednostiZaIzmenu() {
        String stoVal = (idSto == null) ? "NULL" : idSto.toString();
            return String.format("ukupanIznos=%d, idKonobara=%d, idGosta=%d, idSto=%s, naplacena=%d",
            ukupanIznos, idKonobara, idGosta, stoVal, (naplacena?1:0));
    }

    public boolean isNaplacena() {
        return naplacena;
    }

    public void setNaplacena(boolean naplacena) {
        this.naplacena = naplacena;
    }
}
