/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author vidak
 */
public class TerminSmene implements ApstraktniDomenskiObjekat {
    private int idTerSmene;
    private Date datum;
    private Time pocetakSmene;
    private Time krajSmene;

    public TerminSmene() { }
    public TerminSmene(int idTerSmene, Date datum, Time pocetakSmene, Time krajSmene) {
        this.idTerSmene = idTerSmene; 
        this.datum = datum; 
        this.pocetakSmene = pocetakSmene; 
        this.krajSmene = krajSmene;
    }

    public int getIdTerSmene() { 
        return idTerSmene; 
    }
    public void setIdTerSmene(int idTerSmene) { 
        this.idTerSmene = idTerSmene; 
    }
    public Date getDatum() { 
        return datum; 
    }
    public void setDatum(Date datum) { 
        this.datum = datum; 
    }
    public Time getPocetakSmene() { 
        return pocetakSmene;
    }
    public void setPocetakSmene(Time pocetakSmene) { 
        this.pocetakSmene = pocetakSmene;
    }
    public Time getKrajSmene() { 
        return krajSmene; 
    }
    public void setKrajSmene(Time krajSmene) {
        this.krajSmene = krajSmene;
    }

    @Override public String vratiNazivTabele() { 
        return "terminSmene";
    }
    @Override public List<ApstraktniDomenskiObjekat> vratiListu(ResultSet rs) throws Exception {
        List<ApstraktniDomenskiObjekat> out = new ArrayList<>(); 
        while (rs.next()) out.add(vratiObjekatIzRS(rs)); 
        return out;
    }
    @Override public String vratiKoloneZaUbacivanje() { 
        return "(datum, pocetakSmene, krajSmene)"; 
    }
    @Override public String vratiVrednostiZaUbacivanje() { 
        return String.format("('%s','%s','%s')", datum, pocetakSmene, krajSmene); 
    }
    @Override public String vratiPrimarniKljuc() { 
        return "idTerSmene = " + idTerSmene;
    }
    @Override public ApstraktniDomenskiObjekat vratiObjekatIzRS(ResultSet rs) throws Exception {
        TerminSmene t = new TerminSmene();
        t.idTerSmene = rs.getInt("idTerSmene");
        t.datum = rs.getDate("datum");
        t.pocetakSmene = rs.getTime("pocetakSmene");
        t.krajSmene = rs.getTime("krajSmene");
        return t;
    }
    @Override public String vratiVrednostiZaIzmenu() {
        return String.format("datum='%s', pocetakSmene='%s', krajSmene='%s'", datum, pocetakSmene, krajSmene);
    }
}
