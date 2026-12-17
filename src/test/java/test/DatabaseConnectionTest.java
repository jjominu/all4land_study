package test;

import java.sql.Connection;
import java.sql.DriverManager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConnectionTest {
    @Test
    @EnabledIfEnvironmentVariable(named = "BOARD_DB_URL", matches = ".+")
    void connectsToConfiguredDatabase() throws Exception {
        try (Connection connection = DriverManager.getConnection(
                System.getenv("BOARD_DB_URL"), System.getenv("BOARD_DB_USER"),
                System.getenv("BOARD_DB_PASSWORD"))) {
            assertTrue(connection.isValid(3));
        }
    }
}
