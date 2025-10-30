/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author vidak
 */
public class Jelo implements ApstraktniDomenskiObjekat {
    private int idJelo;
    private String naziv;
    private int cena;

    public Jelo() { }
    public Jelo(int idJelo, String naziv, int cena) { 
        this.idJelo = idJelo; 
        this.naziv = naziv; 
        this.cena = cena; }

    public int getIdJelo() { 
        return idJelo; 
    }
    public void setIdJelo(int idJelo) { 
        this.idJelo = idJelo; 
    }
    public String getNaziv() { 
        return naziv; 
    }
    public void setNaziv(String naziv) { 
        this.naziv = naziv; 
    }
    public int getCena() {
        return cena;
    }
    public void setCena(int cena) { 
        this.cena = cena; 
    }

    @Override public String vratiNazivTabele() { return "jelo"; }
    @Override public List<ApstraktniDomenskiObjekat> vratiListu(ResultSet rs) throws Exception {
        List<ApstraktniDomenskiObjekat> out = new ArrayList<>();
        while (rs.next()) out.add(vratiObjekatIzRS(rs)); 
        return out;
    }
    @Override public String vratiKoloneZaUbacivanje() { 
        return "(naziv, cena)"; 
    }
    @Override public String vratiVrednostiZaUbacivanje() { 
        return String.format("('%s', %d)", naziv, cena);
    }
    @Override public String vratiPrimarniKljuc() { 
        return "idJelo = " + idJelo;
    }
    @Override public ApstraktniDomenskiObjekat vratiObjekatIzRS(ResultSet rs) throws Exception {
        Jelo j = new Jelo(); j.idJelo = rs.getInt("idJelo");
        j.naziv = rs.getString("naziv"); 
        j.cena = rs.getInt("cena"); 
        return j;
    }
    @Override public String vratiVrednostiZaIzmenu() { 
        return String.format("naziv='%s', cena=%d", naziv, cena); 
    }
}
