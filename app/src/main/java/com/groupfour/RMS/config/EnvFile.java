package com.groupfour.RMS.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Reads the local {@code .env} file used for database credentials.
 *
 * <p>The file is never bundled or committed: the application looks for it
 * starting at the working directory and walking up towards the project root,
 * so it works both from the project root and from the {@code app} module.
 * Set {@code RMS_ENV_FILE} to an absolute path to use a different file.</p>
 *
 * <p>Supported syntax is the usual dotenv subset: {@code KEY=value} lines,
 * {@code #} comments, an optional {@code export } prefix, and single or double
 * quotes around values. Inline {@code #} is kept as part of the value so
 * passwords containing it are not silently truncated. Nothing is logged.</p>
 */
public final class EnvFile {

    private static final String FILE_NAME = ".env";
    private static final String OVERRIDE_VARIABLE = "RMS_ENV_FILE";
    private static final int MAX_PARENT_LEVELS = 5;

    private EnvFile() {
    }

    /** Returns the configured or nearest {@code .env} file, if one exists. */
    public static Optional<Path> find() {
        String configured = System.getenv(OVERRIDE_VARIABLE);
        if (configured != null && !configured.isBlank()) {
            Path path = Path.of(configured).toAbsolutePath().normalize();
            return Files.isRegularFile(path) ? Optional.of(path) : Optional.empty();
        }

        Path directory = Path.of(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        for (int level = 0; level <= MAX_PARENT_LEVELS && directory != null; level++, directory = directory.getParent()) {
            Path candidate = directory.resolve(FILE_NAME);
            if (Files.isRegularFile(candidate)) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    /** Reads {@code KEY=VALUE} pairs from the given file. Shell variables are not merged here. */
    public static Map<String, String> read(Path path) throws IOException {
        Map<String, String> values = new LinkedHashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                firstLine = false;

                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("export ")) {
                    trimmed = trimmed.substring("export ".length()).trim();
                }
                int separator = trimmed.indexOf('=');
                if (separator <= 0) {
                    continue;
                }
                String key = trimmed.substring(0, separator).trim();
                String value = trimmed.substring(separator + 1).trim();
                values.put(key, unquote(value));
            }
        }
        return values;
    }

    private static String unquote(String value) {
        if (value.length() < 2) {
            return value;
        }
        char first = value.charAt(0);
        char last = value.charAt(value.length() - 1);
        if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
