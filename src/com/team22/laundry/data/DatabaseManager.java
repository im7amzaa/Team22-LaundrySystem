package com.team22.laundry.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data Tier helper: opens SQLite connections and applies database/schema.sql.
 * Run the application from the project root so the relative path below resolves.
 */
public class DatabaseManager {

    public static Connection connect(String jdbcUrl) throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement s = conn.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initializeSchema(Connection conn) throws SQLException, IOException {
        Path schemaPath = resolveSchemaPath();
        String sql = Files.readString(schemaPath);
        try (Statement stmt = conn.createStatement()) {
            for (String part : sql.split(";")) {
                StringBuilder nonComment = new StringBuilder();
                for (String line : part.split("\\R")) {
                    String trimmedLine = line.trim();
                    if (!trimmedLine.isEmpty() && !trimmedLine.startsWith("--")) {
                        nonComment.append(line).append('\n');
                    }
                }
                String executable = nonComment.toString().trim();
                if (!executable.isEmpty()) {
                    stmt.execute(executable);
                }
            }
        }
    }

    private static Path resolveSchemaPath() throws IOException {
        Path direct = Path.of("database/schema.sql");
        if (Files.isRegularFile(direct)) {
            return direct;
        }
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("database/schema.sql");
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IOException("Could not locate database/schema.sql");
    }
}
