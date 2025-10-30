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
public class Gost implements ApstraktniDomenskiObjekat {
    private Integer idGosta;
    private String ime;
    private String prezime;
    private Integer idSto; // FK

    public Gost() { }
    public Gost(Integer idGosta, String ime, String prezime, Integer idSto) {
        this.idGosta = idGosta; 
        this.ime = ime; 
        this.prezime = prezime; 
        this.idSto = idSto;
    }

    public Integer getIdGosta(){
        return idGosta; 
    }
    public void setIdGosta(Integer idGosta) { 
        this.idGosta = idGosta; 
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
    public Integer getIdSto() { 
        return idSto; 
    }
    public void setIdSto(Integer idSto) { 
        this.idSto = idSto; 
    }

    @Override public String vratiNazivTabele() { 
        return "gost"; 
    }
    @Override public List<ApstraktniDomenskiObjekat> vratiListu(ResultSet rs) throws Exception {
        List<ApstraktniDomenskiObjekat> out = new ArrayList<>(); 
        while (rs.next()) out.add(vratiObjekatIzRS(rs)); 
        return out;
    }
    @Override public String vratiKoloneZaUbacivanje() { 
        return "(ime, prezime, idSto)"; 
    }
    @Override public String vratiVrednostiZaUbacivanje() { 
        return String.format("('%s','%s',%d)", ime, prezime, idSto); 
    }
    @Override public String vratiPrimarniKljuc() { 
        return "idGosta = " + idGosta; 
    }
    @Override public ApstraktniDomenskiObjekat vratiObjekatIzRS(ResultSet rs) throws Exception {
        Gost g = new Gost();
        g.idGosta = rs.getInt("idGosta");
        g.ime = rs.getString("ime");
        g.prezime = rs.getString("prezime");
        g.idSto = rs.getInt("idSto");
        return g;
    }
    @Override public String vratiVrednostiZaIzmenu() {
        return String.format("ime='%s', prezime='%s', idSto=%d", ime, prezime, idSto);
    }
}
