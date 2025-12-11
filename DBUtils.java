package app;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBUtils {

    private static final String URL = "jdbc:mysql://localhost:3306/employmentapplication";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
