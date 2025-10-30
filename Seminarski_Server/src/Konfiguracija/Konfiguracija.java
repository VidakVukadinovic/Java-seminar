/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Konfiguracija;

/**
 *
 * @author vidak
 */


import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Properties;




 public class Konfiguracija {

    private static Konfiguracija instance;
    private Properties konfiguracija;

    private final String putanja = "C:\\Users\\vidak\\Documents\\NetBeansProjects\\Seminarski_Server\\config.properties";

    private Konfiguracija() {
        konfiguracija = new Properties();
        File file = new File(putanja);

        if (file.exists()) {
            try {
                konfiguracija.load(new FileInputStream(file));
            } catch (IOException ex) {
                ex.printStackTrace(); 
            }
        } else {
            // default vrednosti
            konfiguracija.setProperty("url", "jdbc:mysql://localhost:3306/restoran_db");
            konfiguracija.setProperty("username", "root");
            konfiguracija.setProperty("password", "");
            konfiguracija.setProperty("port", "9000");

            try {
                konfiguracija.store(new FileOutputStream(file), null);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    public static Konfiguracija getInstance() {
        if (instance == null) {
            instance = new Konfiguracija();
        }
        return instance;
    }

    public String getProperty(String key) {
        return konfiguracija.getProperty(key, "n/a");
    }

    public void setProperty(String key, String value) {
        konfiguracija.setProperty(key, value);
    }

    public void sacuvajIzmene() {
        try {
            konfiguracija.store(new FileOutputStream(putanja), null);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
