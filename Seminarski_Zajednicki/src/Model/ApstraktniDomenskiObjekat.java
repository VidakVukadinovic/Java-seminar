/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.io.Serializable;
import java.util.List;
import java.sql.ResultSet;
/**
 *
 * @author vidak
 */
    public interface ApstraktniDomenskiObjekat extends Serializable {
    String vratiNazivTabele();
    List<ApstraktniDomenskiObjekat> vratiListu(ResultSet rs) throws Exception;
    String vratiKoloneZaUbacivanje();
    String vratiVrednostiZaUbacivanje();
    String vratiPrimarniKljuc();
    ApstraktniDomenskiObjekat vratiObjekatIzRS(ResultSet rs) throws Exception;
    String vratiVrednostiZaIzmenu();
    
    }

