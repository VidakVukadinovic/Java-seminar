/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repozitorijum_baza_implementacija;

import Model.ApstraktniDomenskiObjekat;
import Model.Narudzbenica;
import repozitorijum_baza.DBConnectionFactory;
import repozitorijum_baza.DBRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author vidak
 */
public class DBBroker implements DBRepository<ApstraktniDomenskiObjekat> {

    @Override
    public List<ApstraktniDomenskiObjekat> ucitajSve(ApstraktniDomenskiObjekat param, String uslov) throws Exception {
        List<ApstraktniDomenskiObjekat> lista = new ArrayList<>();

        StringBuilder upit = new StringBuilder("SELECT * FROM ");
        upit.append(param.vratiNazivTabele());

        if (uslov != null && !uslov.trim().isEmpty()) {
            upit.append(" WHERE ").append(uslov);
        }

        System.out.println(upit);

        try (Statement st = DBConnectionFactory.getInstance().getConnection().createStatement();
             ResultSet rs = st.executeQuery(upit.toString())) {

            lista = param.vratiListu(rs); // ADO mapira RS -> lista objekata
        }

        return lista;
    }

    @Override
            public int dodaj(ApstraktniDomenskiObjekat param) throws Exception {
            if (param instanceof Model.Narudzbenica) {
                return dodajNarudzbenicu((Model.Narudzbenica) param);
            }

            // generički INSERT za ostale (stavka itd.) – može i dalje da koristi tvoje string upite
            String upit = "INSERT INTO " + param.vratiNazivTabele()
                    + "  " + param.vratiKoloneZaUbacivanje()  
                    + " VALUES " + param.vratiVrednostiZaUbacivanje()  ;

            java.sql.Connection conn = DBConnectionFactory.getInstance().getConnection();
            int key = -1;
            try (java.sql.PreparedStatement pst =
                     conn.prepareStatement(upit, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                int affected = pst.executeUpdate();
                if (affected == 0) throw new java.sql.SQLException("INSERT nije upisao nijedan red.");

                try (java.sql.ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) key = rs.getInt(1);
                }
            } catch (java.sql.SQLException e) {
                System.err.println("[SQL ERR-other] " + e.getMessage());
                throw e;
            }
            return key; // za Stavku će biti 0/-1, što je OK (kompozitni PK)
        }

        private int dodajNarudzbenicu(Model.Narudzbenica n) throws Exception {
                var conn = DBConnectionFactory.getInstance().getConnection();

                String sql = "INSERT INTO narudzbenica " +
                             "(datum, idKonobara, idSto, ukupanIznos) " +
                             "VALUES (?,?,?,?)";

                try (var ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    ps.setTimestamp(1, new java.sql.Timestamp(n.getDatum().getTime()));
                    ps.setInt(2, n.getIdKonobara());
                    ps.setInt(3, n.getIdSto());
                    ps.setInt(4, n.getUkupanIznos());    // <-- BITNO: total koji si gore izračunao
                    ps.executeUpdate();

                    try (var rs = ps.getGeneratedKeys()) {
                        if (rs.next()) return rs.getInt(1);
                    }
                    throw new Exception("Nema generisanog ID za narudžbenicu.");
                }
        }

    @Override
    public void izmeni(ApstraktniDomenskiObjekat param) throws Exception {
        String upit = "UPDATE " + param.vratiNazivTabele()
                + " SET " + param.vratiVrednostiZaIzmenu()
                + " WHERE " + param.vratiPrimarniKljuc();

        System.out.println(upit);

        try (Statement st = DBConnectionFactory.getInstance().getConnection().createStatement()) {
            st.executeUpdate(upit);
        }
    }

    @Override
    public void obrisi(ApstraktniDomenskiObjekat param) throws Exception {
        String upit = "DELETE FROM " + param.vratiNazivTabele()
                + " WHERE " + param.vratiPrimarniKljuc();

        System.out.println(upit);

        try (Statement st = DBConnectionFactory.getInstance().getConnection().createStatement()) {
            st.executeUpdate(upit);
        }
    }

    @Override
    public List<ApstraktniDomenskiObjekat> ucitajSve() throws Exception {
        throw new UnsupportedOperationException("Pozovi ucitajSve(T param, String uslov).");
    }
    public int sacuvajNarudzbenicuIVratiId(Model.Narudzbenica n) throws Exception {
    String sql = "INSERT INTO narudzbenica (datum, ukupanIznos, idKonobara, idGosta, idSto) VALUES (?,?,?,?,?)";
    try (java.sql.PreparedStatement ps = DBConnectionFactory.getInstance()
            .getConnection().prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
        ps.setTimestamp(1, new java.sql.Timestamp(n.getDatum().getTime()));
        ps.setDouble(2, n.getUkupanIznos());
        ps.setInt(3, n.getIdKonobara());
        if (n.getIdGosta() == 0) ps.setNull(4, java.sql.Types.INTEGER); else ps.setInt(4, n.getIdGosta());
        ps.setInt(5, n.getIdSto());
        System.out.println("[DB] bind ukupanIznos = " + n.getUkupanIznos());
        ps.executeUpdate();
        try (java.sql.ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                int id = rs.getInt(1);
                n.setIdNarudzbenica(id);
                return id;
            }
        }
    }
    throw new Exception("Nije dobijen generisani ID narudžbenice.");
}

    public int getCenaJelaByIdInt(int idJelo) throws SQLException, Exception {
        var conn = DBConnectionFactory.getInstance().getConnection();
        try (var ps = conn.prepareStatement("SELECT cena FROM jelo WHERE idJelo=?")) {
        ps.setInt(1, idJelo);
        try (var rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
    }
    throw new Exception("Jelo sa id=" + idJelo + " ne postoji.");
    }

    public void obrisiStavkeZaNarudzbenicu(int idNar) throws Exception {
    var conn = DBConnectionFactory.getInstance().getConnection();
    try (var ps = conn.prepareStatement(
        "DELETE FROM stavkaNarudzbenice WHERE idNarudzbenica=?")) {
        ps.setInt(1, idNar);
        ps.executeUpdate();
    }
}

}
