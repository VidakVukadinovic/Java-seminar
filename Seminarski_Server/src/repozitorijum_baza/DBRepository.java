/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package repozitorijum_baza;
/**
 *
 * @author vidak
 * @param <T>
 */
public interface DBRepository<T> extends repozitorijum.Repozitorijum{

    default void uspostaviKonekcijuSaBazom() throws Exception {
    DBConnectionFactory.getInstance().getConnection();//Bitno da postoji otvorena konekcija
}

        default void raskiniKonekcijuSaBazom() throws Exception {
            var con = DBConnectionFactory.getInstance().getConnection();
            if (con != null && !con.isClosed()) {
                con.close();
                System.out.println("[DB] CLOSE conn=" + System.identityHashCode(con));
            }
        }

        default void potvrdiTransakciju() throws Exception {
            var con = DBConnectionFactory.getInstance().getConnection();
            if (con != null && !con.isClosed()) {
                con.commit();
            }
        }

        default void ponistiTransakciju() throws Exception {
            var con = DBConnectionFactory.getInstance().getConnection();
            if (con != null && !con.isClosed()) {
                con.rollback();
            } else {
                System.out.println("[DB] ROLLBACK preskocen (connection null/closed)");
            }

        }

}
