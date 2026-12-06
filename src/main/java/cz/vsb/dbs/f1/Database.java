package cz.vsb.dbs.f1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private static final String URL = "jdbc:postgresql://bayer.cs.vsb.cz:5432/OTA0039";
    private static final String USER = "OTA0039";
    private static final String PASSWORD = "VW4LyJ53QUUS13KG";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
