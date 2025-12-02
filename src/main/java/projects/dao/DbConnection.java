package projects.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import projects.exception.DbException;

public class DbConnection {

    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String SCHEMA = "projects";
    private static final String USER = "projects";
    private static final String PASSWORD = "projects123"; // change to your password

    public static Connection getConnection() {
        String uri = String.format("jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=UTC",
                HOST, PORT, SCHEMA);

        try {
            Connection conn = DriverManager.getConnection(uri, USER, PASSWORD);
            System.out.println("Connection successful!");
            return conn;
        } catch (SQLException e) {
            System.out.println("Connection failed!");
            throw new DbException("Unable to connect to database.", e);
        }
    }
}
