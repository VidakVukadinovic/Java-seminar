/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;
import KomunikacijaZ.Odgovor;
import KomunikacijaZ.Posiljalac;
import KomunikacijaZ.Primalac;
import KomunikacijaZ.Zahtev;
import java.io.IOException;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;
import Operacije.LoginSO;
import KomunikacijaZ.Operacije;
import Model.Narudzbenica;
import Model.StavkaNarudzbenice;
import Operacije.IzmeniNarudzbenicuSO;
import Operacije.PotvrdiNaplacenuSO;

// >>> prilagodi ova dva importa tvom projektu <<<
import Model.*;          // Konobar, Sto, Gost, Jelo, Narudzbenica, StavkaNarudzbenice, TerminSmene
import Operacije.*;     // sve SO klase: LoginSO, UcitajStolovePoKriterijumuSO, ...
import java.util.List;
import repozitorijum_baza.DBRepository;

/**
 * Obrada zahteva – bez Controller sloja, sa jednostavnim Odgovor.setOdgovor(obj).
 * Svaki case direktno poziva odgovarajuću SO klasu.
 */
public class ObradaKlijentskihZahteva extends Thread {

    private final Socket socket;
    private final Posiljalac posiljalac;
    private final Primalac primalac;
    private volatile boolean kraj = false;

    public ObradaKlijentskihZahteva(Socket socket) {
        this.socket = socket;
        this.posiljalac = new Posiljalac(socket);
        this.primalac   = new Primalac(socket);
    }

    @Override
    public void run() {
        while (!kraj) {
            try {
                Object o = primalac.primi();
                if (!(o instanceof Zahtev zahtev)) break;

                Odgovor odgovor = new Odgovor();

                try {
                    switch (zahtev.getOperacija()) {

                        // KONOBAR 
                        case Operacije.LOGIN: {
                            LoginSO so = new LoginSO();
                            so.izvrsi((Konobar) zahtev.getParametar(), null);
                            odgovor.setOdgovor(so.getUlogovani());
                            break;
                        }
                        case Operacije.KREIRAJ_KONOBARA: {
                            new UbaciKonobaraSO().izvrsi((Konobar) zahtev.getParametar(), null);
                            odgovor.setOdgovor(null);
                            break;
                        }
                        case Operacije.PRETRAZI_KONOBARE: {
                            UcitajKonobarePoKriterijumu so = new UcitajKonobarePoKriterijumu();
                            so.izvrsi(null, (String) zahtev.getParametar());  // where ili null
                            odgovor.setOdgovor(so.getKonobari());
                            break;
                        }
                        case Operacije.IZMENI_KONOBARA: {
                            new IzmeniKonobaraSO().izvrsi((Konobar) zahtev.getParametar(), null);
                            odgovor.setOdgovor(null);
                            break;
                        }
                        case Operacije.OBRISI_KONOBARA: {
                            new ObrisiKonobaraSO().izvrsi((Konobar) zahtev.getParametar(), null);
                            odgovor.setOdgovor(null);
                            break;
                        }

                        // STO 
                        case Operacije.PRETRAZI_STOLOVE: {
                            UcitajStolovePoKriterijumuSO so = new UcitajStolovePoKriterijumuSO();
                            so.izvrsi(null, (String) zahtev.getParametar());
                            odgovor.setOdgovor(so.getStolovi());
                            break;
                        }
                        case Operacije.IZMENI_STO: {
                            new IzmeniStoSO().izvrsi((Sto) zahtev.getParametar(), null);
                            odgovor.setOdgovor(null);
                            break;
                        }
                        // JELO 
                        case Operacije.UCITAJ_JELA: {
                                UcitajJelaSO so = new UcitajJelaSO();
                                so.izvrsi(null, null);                  // bez parametara
                                // System.out.println("UCITAJ_JELA size=" + so.getJela().size());
                                odgovor.setOdgovor(so.getJela());       // VAŽNO: samo setujemo u zajednički 'odgovor'
                                break;                                  // slanje je na dnu, isto kao i za ostale
                            }
                        case Operacije.KREIRAJ_JELO: {
                            new UbaciJeloSO().izvrsi((Jelo) zahtev.getParametar(), null);
                            odgovor.setOdgovor(null);
                            break;
                        }
                        case Operacije.PRETRAZI_JELA: {
                            UcitajJeloPoKriterijumuSO so = new UcitajJeloPoKriterijumuSO();
                            so.izvrsi(null, (String) zahtev.getParametar());
                            odgovor.setOdgovor(so.getJela());
                            break;
                        }
                        case Operacije.IZMENI_JELO: {
                            new IzmeniJeloSO().izvrsi((Jelo) zahtev.getParametar(), null);
                            odgovor.setOdgovor(null);
                            break;
                        }
                        case Operacije.OBRISI_JELO: {
                            new ObrisiJeloSO().izvrsi((Jelo) zahtev.getParametar(), null);
                            odgovor.setOdgovor(null);
                            break;
                        }

                        // GOST 
                        case Operacije.KREIRAJ_GOSTA: {
                            new KreirajGostaSO().izvrsi((Gost)zahtev.getParametar(),null);
                            odgovor.setOdgovor(null);          // vrati Gosta sa ID-jem
                            break;
                        }
                        case Operacije.PRETRAZI_GOSTE: {
                            UcitajGostePoKriterijumuSO so = new UcitajGostePoKriterijumuSO();
                            so.izvrsi(null, (String) zahtev.getParametar());
                            odgovor.setOdgovor(so.getGosti());
                            break;
                        }
                        case Operacije.OBRISI_GOSTA: {
                            int id = (int) zahtev.getParametar();
                            ObrisiGosteSO og = new ObrisiGosteSO();
                            og.izvrsi(null, zahtev.getParametar());
                            odgovor.setOdgovor(Boolean.TRUE);
                            break;
                        }

                        // NARUDŽBENICA / STAVKA 
                        case Operacije.KREIRAJ_NARUDZBENICU: {
                            try {
                                UbaciNarudzbenicuSO so = new UbaciNarudzbenicuSO();
                                // VAŽNO: parametar je Object[]{ Narudzbenica, List<StavkaNarudzbenice> }
                                so.izvrsi(zahtev.getParametar(), null);
                                // Klijentu vraćamo samo ID (Number), nikako Exception/objekte:
                                odgovor.setOdgovor(so.getIdNarudzbenice());
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                odgovor.setOdgovor(null); // klijent to prepoznaje kao neuspeh
                            }
                            break;
                            }
                            case Operacije.IZMENI_NARUDZBENICU : {
                                IzmeniNarudzbenicuSO so = new IzmeniNarudzbenicuSO();
                                so.izvrsi((Model.Narudzbenica)zahtev.getParametar(), null);
                                odgovor.setOdgovor("OK");
                                break;
                        }
                            
                            case Operacije.POTVRDI_NAPLACENU: {
                                PotvrdiNaplacenuSO so = new PotvrdiNaplacenuSO();
                                so.izvrsi((Model.Narudzbenica) zahtev.getParametar(), null);
                                odgovor.setOdgovor("OK");
                                break;
                            }
                        
                        case Operacije.PRETRAZI_NARUDZBENICE: {
                            UcitajNarudzbenicePoKriterijumuSO so = new UcitajNarudzbenicePoKriterijumuSO();
                            so.izvrsi(null, (String) zahtev.getParametar()); // where ili null
                            odgovor.setOdgovor(so.getNarudzbenice());
                            break;
                        }
                        default:
                            System.out.println("Greška: operacija ne postoji -> " + zahtev.getOperacija());
                    }

                } catch (Exception e) {
                    // Pošto Odgovor nema uspesno/greska, prosledimo ceo exception ili poruku
                    odgovor.setOdgovor(e);
                }

                posiljalac.posalji(odgovor);

            } catch (Exception ex) {
                Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
                break; // prekid niti za ovog klijenta
            }
        }
        zaustaviKlijenta();
    }

    public void zaustaviKlijenta() {
        kraj = true;
        try { socket.close(); } catch (IOException ignore) {}
        interrupt();
    }
}