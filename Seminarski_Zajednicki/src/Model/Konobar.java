/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.io.Serializable;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author vidak
 */
public class Konobar implements ApstraktniDomenskiObjekat {
    private int idKonobara;
    private String ime;
    private String prezime;
    private String korisnickoIme;
    private String lozinka;

    public Konobar() { }
    public Konobar(int idKonobara, String ime, String prezime, String korisnickoIme, String lozinka) {
        this.idKonobara = idKonobara;
        this.ime = ime; 
        this.prezime = prezime;
        this.korisnickoIme = korisnickoIme; 
        this.lozinka = lozinka;
    }

    public int getIdKonobara() { 
        return idKonobara; 
    }
    public void setIdKonobara(int idKonobara) { 
        this.idKonobara = idKonobara; 
    }
    public String getIme() { 
        return ime; 
    }
    public void setIme(String ime) { 
        this.ime = ime; 
    }
    public String getPrezime() { 
        return prezime; 
    }
    public void setPrezime(String prezime) { 
        this.prezime = prezime; 
    }
    public String getKorisnickoIme() { 
        return korisnickoIme; 
    }
    public void setKorisnickoIme(String korisnickoIme) { 
        this.korisnickoIme = korisnickoIme; 
    }
    public String getLozinka() { 
        return lozinka; 
    }
    public void setLozinka(String lozinka) { 
        this.lozinka = lozinka; 
    }

    @Override public String vratiNazivTabele() { 
        return "konobar"; 
    }
    @Override public List<ApstraktniDomenskiObjekat> vratiListu(ResultSet rs) throws Exception {
        List<ApstraktniDomenskiObjekat> list = new ArrayList<>(); 
        while(rs.next()) list.add(vratiObjekatIzRS(rs)); 
        return list;
    }
    @Override public String vratiKoloneZaUbacivanje() { 
        return "(ime, prezime, korisnickoIme, lozinka)";
    }
    @Override public String vratiVrednostiZaUbacivanje() { 
        return String.format("('%s','%s','%s','%s')", ime, prezime, korisnickoIme, lozinka); 
    }
    @Override public String vratiPrimarniKljuc() { 
        return "idKonobara = " + idKonobara;
    }
    @Override public ApstraktniDomenskiObjekat vratiObjekatIzRS(ResultSet rs) throws Exception {
        Konobar k = new Konobar();
        k.idKonobara = rs.getInt("idKonobara");
        k.ime = rs.getString("ime");
        k.prezime = rs.getString("prezime");
        k.korisnickoIme = rs.getString("korisnickoIme");
        k.lozinka = rs.getString("lozinka");
        return k;
    }
    @Override public String vratiVrednostiZaIzmenu() {
        return String.format("ime='%s', prezime='%s', korisnickoIme='%s', lozinka='%s'", ime, prezime, korisnickoIme, lozinka);
    }
}
