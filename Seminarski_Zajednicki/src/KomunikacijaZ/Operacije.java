/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package KomunikacijaZ;

import java.io.Serializable;

/**
 *
 * @author vidak
 */
public class Operacije implements Serializable {
    // KONOBAR
    public static final int LOGIN = 1;
    public static final int KREIRAJ_KONOBARA = 2;
    public static final int PRETRAZI_KONOBARE = 3;
    public static final int IZMENI_KONOBARA = 4;
    public static final int OBRISI_KONOBARA = 5;

    // STO
    public static final int KREIRAJ_STO = 6;
    public static final int PRETRAZI_STOLOVE = 7;
    public static final int IZMENI_STO = 8;
    public static final int OBRISI_STO = 9;

    // JELO
    public static final int KREIRAJ_JELO = 10;
    public static final int PRETRAZI_JELA = 11;
    public static final int IZMENI_JELO = 12;
    public static final int OBRISI_JELO = 13;
    public static final int UCITAJ_JELA = 26;

    // GOST
    public static final int KREIRAJ_GOSTA = 14;
    public static final int PRETRAZI_GOSTE = 15;
    public static final int IZMENI_GOSTA = 16;
    public static final int OBRISI_GOSTA = 17;

    // NARUDZBENICA
    public static final int KREIRAJ_NARUDZBENICU = 18;
    public static final int PRETRAZI_NARUDZBENICE = 19;
    public static final int IZMENI_NARUDZBENICU = 27;
    public static final int POTVRDI_NAPLACENU = 28;
    

}