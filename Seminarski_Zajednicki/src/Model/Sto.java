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

public class Sto implements ApstraktniDomenskiObjekat {
    private Integer idSto;
    private String status; // "FREE" / "OCCUPIED"

    public Sto() { }
    public Sto(Integer idSto, String status) { 
        this.idSto = idSto; this.status = status;
    }

    public Integer getIdSto() {
        return idSto; 
    }
    public void setIdSto(Integer idSto) { 
        this.idSto = idSto; 
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) { 
        this.status = status; 
    }

    @Override public String vratiNazivTabele() { 
        return "sto"; 
    }
    @Override public List<ApstraktniDomenskiObjekat> vratiListu(ResultSet rs) throws Exception {
        List<ApstraktniDomenskiObjekat> out = new ArrayList<>(); 
        while (rs.next()) out.add(vratiObjekatIzRS(rs));
        return out;
    }
    @Override public String vratiKoloneZaUbacivanje() {
        return "(status)"; 
    }
    @Override public String vratiVrednostiZaUbacivanje() { 
        return String.format("('%s')", status); 
    }
    @Override public String vratiPrimarniKljuc() { 
        return "idSto = " + idSto;
    }
    @Override public ApstraktniDomenskiObjekat vratiObjekatIzRS(ResultSet rs) throws Exception {
        Sto s = new Sto(); s.idSto = rs.getInt("idSto"); 
        s.status = rs.getString("status"); return s;
    }
    @Override public String vratiVrednostiZaIzmenu() {
        return String.format("status='%s'", status); 
    }
}
