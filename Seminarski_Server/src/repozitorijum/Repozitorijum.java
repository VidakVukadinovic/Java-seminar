/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package repozitorijum;

/**
 *
 * @author vidak
 */

import java.util.List;
import Model.ApstraktniDomenskiObjekat;


public interface Repozitorijum<T extends ApstraktniDomenskiObjekat>{
    
    List<T> ucitajSve(T param, String uslov) throws Exception;  // SELECT sa WHERE
    int dodaj(T param) throws Exception;                       // INSERT
    void izmeni(T param) throws Exception;                     // UPDATE
    void obrisi(T param) throws Exception;                     // DELETE
    List<T> ucitajSve() throws Exception;                      // SELECT * bez uslova
}