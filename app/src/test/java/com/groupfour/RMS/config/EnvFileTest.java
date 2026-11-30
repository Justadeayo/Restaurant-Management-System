package com.groupfour.RMS.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnvFileTest {

    @TempDir
    Path tempDir;

    @Test
    void readsKeysIgnoresCommentsAndKeepsSpecialCharacters() throws IOException {
        Path env = tempDir.resolve(".env");
        Files.writeString(env, """
                # Local database settings
                DB_URL=jdbc:mysql://localhost:3306/restaurant_management

                export DB_USER="root user"
                DB_PASSWORD='pa#ss=word'
                BROKEN_LINE
                """, StandardCharsets.UTF_8);

        Map<String, String> values = EnvFile.read(env);

        assertEquals("jdbc:mysql://localhost:3306/restaurant_management", values.get("DB_URL"));
        assertEquals("root user", values.get("DB_USER"));
        assertEquals("pa#ss=word", values.get("DB_PASSWORD"));
        assertFalse(values.containsKey("BROKEN_LINE"));
    }

    @Test
    void missingFileThrowsIOException() {
        assertThrows(IOException.class, () -> EnvFile.read(tempDir.resolve("missing.env")));
    }
}
