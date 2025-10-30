/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

/**
 *
 * @author vidak
 */
import Konfiguracija.Konfiguracija;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Server extends Thread {

    private volatile boolean running = false;
    private ServerSocket serverSocket;
    private final List<ObradaKlijentskihZahteva> klijenti =
            Collections.synchronizedList(new ArrayList<>());

    @Override
    public void run() {
        try {
            int port = Integer.parseInt(Konfiguracija.getInstance().getProperty("port"));
            serverSocket = new ServerSocket(port);
            running = true;
            System.out.println("Server je pokrenut na portu " + port);

            while (running) {
                try {
                    Socket s = serverSocket.accept(); // blokira dok se neko ne poveže
                    System.out.println("Klijent povezan: " + s.getRemoteSocketAddress());

                    ObradaKlijentskihZahteva nit = new ObradaKlijentskihZahteva(s);
                    klijenti.add(nit);
                    nit.start();
                } catch (SocketException se) {
                    // očekivano prilikom gašenja servera (close na ServerSocket)
                    if (running) se.printStackTrace();
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            ugasiResurse();
        }
    }

    /** Pozovi iz forme na Stop. */
    public void zaustaviServer() {
        running = false;
        try {
            // prekini sve klijentske niti
            synchronized (klijenti) {
                for (ObradaKlijentskihZahteva nit : klijenti) {
                    nit.zaustaviKlijenta();
                }
                klijenti.clear();
            }
            // ovo će izbaciti accept() iz blokade
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            this.interrupt();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void ugasiResurse() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignore) {}
        System.out.println("Server zaustavljen.");
    }
}
