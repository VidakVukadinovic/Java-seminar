/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Forme.Login;
import Model.Konobar;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;

/**
 *
 * @author vidak
 */
public class LoginKontroler {
    
    private final Login login;
    
    public LoginKontroler(Login login){
        this.login = login;
        addActionListener();
    }
    
    
    private void addActionListener() {
        
         login.loginAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                 String username = login.getjTextFieldUsername().getText().trim();
                 String password=String.valueOf(login.getJPasswordField().getPassword()).trim();
                 
                 
                 
                 
                if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(login, "Email i šifra ne smeju biti prazni.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
                }
                
                if (!username.contains("@") || !username.contains(".")) {
                JOptionPane.showMessageDialog(login, "Email mora sadržati '@' i '.'", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
                }
                 
                 Komunikacija.Komunikacija.getInstance().konekcija();
                 
                 
                 Konobar ulogovani=Komunikacija.Komunikacija.getInstance().login(username, password);
                 if(ulogovani==null){
                     JOptionPane.showMessageDialog(login, "Username i šifra NISU ispravni.", "NEUSPEH", JOptionPane.ERROR_MESSAGE);
                 }else{
                     JOptionPane.showMessageDialog(login, "Username i šifra su ispravni.", "USPEH", JOptionPane.INFORMATION_MESSAGE);
                     Kordinator.Kordinator.getInstance().setUlogovani(ulogovani);
                     login.dispose();
                     Kordinator.Kordinator.getInstance().otvoriGlavnuFormu();
                 }
            }
        });
        
    }

    public void otvoriFormu() {
     login.setVisible(true);


    }
    
}
