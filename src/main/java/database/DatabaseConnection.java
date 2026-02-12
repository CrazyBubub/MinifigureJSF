package database;

import java.sql.Connection;
import java.sql.DriverManager;

import jakarta.faces.context.FacesContext;

public class DatabaseConnection {

    public static Connection open() {
        try {
            Class.forName("org.sqlite.JDBC");

            String absolutePath = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getRealPath("/Database/MinifigureDB.db");

            String url = "jdbc:sqlite:" + absolutePath;

            String devUrl = "jdbc:sqlite:" + "/Users/alex/eclipse-workspace/minifigure-web/src/main/webapp/Database/MinifigureDB.db";
            
            System.out.println("DB URL: " + devUrl);
            return DriverManager.getConnection(devUrl);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}