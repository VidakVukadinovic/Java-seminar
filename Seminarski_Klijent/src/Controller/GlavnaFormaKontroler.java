/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Forme.GlavnaForma;
import Model.Konobar;

/**
 *
 * @author vidak
 */
public class GlavnaFormaKontroler {

    
    private final GlavnaForma gf;
    private Konobar ulogovani;
    
    
    public GlavnaFormaKontroler(GlavnaForma gf) {
        this.gf = gf;        
        addActionListener();
    }
    private void addActionListener() {
        
    }

    
    public void otvoriGlavnuFormu() {

        gf.setVisible(true);
        ulogovani = Kordinator.Kordinator.getInstance().getUlogovani();
        String labela=ulogovani.getIme()+" "+ulogovani.getPrezime();
        gf.getJTextFieldUlogovani().setText(labela);
      

    }
    
}
