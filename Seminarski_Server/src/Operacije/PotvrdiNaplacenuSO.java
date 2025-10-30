/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Operacije;

import Model.Narudzbenica;
import java.sql.Connection;
import java.sql.PreparedStatement;
import repozitorijum_baza.DBConnectionFactory;
/**
 *
 * @author vidak
 */
public class PotvrdiNaplacenuSO extends ApstraktnaGenerickaOperacija{

    @Override
    protected void preduslovi(Object param) throws Exception {
         if (!(param instanceof Narudzbenica n)) throw new Exception("Očekivana narudžbenica.");
        if (n.getIdNarudzbenica() <= 0) throw new Exception("Nedostaje ID narudžbenice.");
    }

    @Override
    protected void izvrsiOperaciju(Object param, Object kljuc) throws Exception {
        Narudzbenica n = (Narudzbenica) param;

        // UVEK radi na postojećoj transakcionoj konekciji
        Connection conn = DBConnectionFactory.getInstance().getConnection();

        // validacija da header postoji
        try (PreparedStatement chk = conn.prepareStatement(
                 "SELECT 1 FROM narudzbenica WHERE idNarudzbenica=? FOR UPDATE")) {
            chk.setInt(1, n.getIdNarudzbenica());
            try (var rs = chk.executeQuery()) {
                if (!rs.next()) throw new Exception("Narudžbenica #"+n.getIdNarudzbenica()+" ne postoji.");
            }
        }

        // Ažuriraj SAMO naplatu 
        int updated;
        try (PreparedStatement ps = conn.prepareStatement(
                 "UPDATE narudzbenica SET naplacena=1 WHERE idNarudzbenica=?")) {
            ps.setInt(1, n.getIdNarudzbenica());
            updated = ps.executeUpdate();
        }
        if (updated == 0) {
            throw new Exception("Naplata nije upisana (0 redova ažurirano).");
        }
    }
    
}
