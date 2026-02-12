package database;

import java.nio.file.Path;

public final class DbConfig {

    private DbConfig() {}

    public static String getDbFilePath() {
        String fromProp = System.getProperty("minifigure.db");
        if (fromProp != null && !fromProp.isBlank()) return fromProp.trim();

        String fromEnv = System.getenv("MINIFIGURE_DB");
        if (fromEnv != null && !fromEnv.isBlank()) return fromEnv.trim();

        // du hast die DB im Projekt unter /Database/MinifigureDB.db liegen
        return "Database/MinifigureDB.db";
    }

    public static String getJdbcUrl() {
        Path p = Path.of(getDbFilePath()).toAbsolutePath().normalize();
        return "jdbc:sqlite:" + p;
    }
}