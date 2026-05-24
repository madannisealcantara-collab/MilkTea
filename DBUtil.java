package Dannise;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * DBUtil — centralizes JDBC connection details so they don't have to be
 * scattered across every class.  Change the URL / credentials here only.
 */
public class DBUtil {

    // ── Connection settings ───────────────────────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/login_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "";

    private DBUtil() {}

    /**
     * Returns a live Connection, or null if the connection fails
     * (caller is expected to show an appropriate error message).
     */
    public static Connection connect() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}