/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 * @author vidak
 */
public class KonSmena implements ApstraktniDomenskiObjekat {
    private int idKonobara;
    private int idTerSmene;
    private Date datumIzdavanja;

    public KonSmena() { }
    public KonSmena(int idKonobara, int idTerSmene, Date datumIzdavanja) {
        this.idKonobara = idKonobara; 
        this.idTerSmene = idTerSmene; 
        this.datumIzdavanja = datumIzdavanja;
    }

    public int getIdKonobara() { 
        return idKonobara; 
    }
    public void setIdKonobara(int idKonobara) {
        this.idKonobara = idKonobara; 
    }
    public int getIdTerSmene() { 
        return idTerSmene; 
    }
    public void setIdTerSmene(int idTerSmene) { 
        this.idTerSmene = idTerSmene; 
    }
    public Date getDatumIzdavanja() {
        return datumIzdavanja;
    }
    public void setDatumIzdavanja(Date datumIzdavanja) { 
        this.datumIzdavanja = datumIzdavanja; 
    }

    @Override public String vratiNazivTabele() { return "konSmena"; }
    @Override public List<ApstraktniDomenskiObjekat> vratiListu(ResultSet rs) throws Exception {
        List<ApstraktniDomenskiObjekat> out = new ArrayList<>(); 
        while (rs.next()) out.add(vratiObjekatIzRS(rs));
        return out;
    }
    @Override public String vratiKoloneZaUbacivanje() {
        return "(idKonobara, idTerSmene, datumIzdavanja)";
    }
    @Override public String vratiVrednostiZaUbacivanje() { 
        return String.format("(%d,%d,'%s')", idKonobara, idTerSmene, datumIzdavanja);
    }
    @Override public String vratiPrimarniKljuc() {
        return "idKonobara=" + idKonobara + " AND idTerSmene=" + idTerSmene; 
    }
    @Override public ApstraktniDomenskiObjekat vratiObjekatIzRS(ResultSet rs) throws Exception {
        KonSmena ks = new KonSmena();
        ks.idKonobara = rs.getInt("idKonobara");
        ks.idTerSmene = rs.getInt("idTerSmene");
        ks.datumIzdavanja = rs.getDate("datumIzdavanja");
        return ks;
    }
    @Override public String vratiVrednostiZaIzmenu() { 
        return String.format("datumIzdavanja='%s'", datumIzdavanja);
    }
}
