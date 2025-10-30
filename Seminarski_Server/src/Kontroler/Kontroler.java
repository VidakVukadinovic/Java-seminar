/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Kontroler;

import Model.Konobar;
import Operacije.LoginSO;
import java.time.Clock;

/**
 *
 * @author vidak
 */
public class Kontroler {
    
    
    public static Kontroler instance;

    public Kontroler() {
    }
    
    public static Kontroler getInstance(){
        if(instance == null){
            instance = new Kontroler();
            
        }
        return instance;
    }
    
    public Konobar ulogujSe(Konobar k )throws Exception{
        LoginSO lo= new LoginSO();
        lo.izvrsi(lo, null);
        System.out.println("controller server dispecer: "+lo.getUlogovani());
        return lo.getUlogovani();

                
    }
    
}
