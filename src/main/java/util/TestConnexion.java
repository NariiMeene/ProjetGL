package util;

import java.sql.Connection;

public class TestConnexion {
    public static void main(String[] args) {
        try (Connection con = ConnexionDB.getConnection()) {
            System.out.println("CONNEXION OK : " + con.getCatalog());
        } catch (Exception e) {
            System.out.println("CONNEXION ECHOUEE :");
            e.printStackTrace();
        }
    }
}