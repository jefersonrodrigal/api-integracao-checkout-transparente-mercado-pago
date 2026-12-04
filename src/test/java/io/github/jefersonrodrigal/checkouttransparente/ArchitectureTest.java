package io.github.jefersonrodrigal.checkouttransparente;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Garante a regra de dependência da Clean Architecture:
 * domain ← application ← (infrastructure, presentation).
 */
class ArchitectureTest {

    private static final String BASE = "io.github.jefersonrodrigal.checkouttransparente.";
    private static final Path SOURCES = Path.of("src/main/java/io/github/jefersonrodrigal/checkouttransparente");

    @Test
    void domainDependsOnNothingElse() throws IOException {
        assertNoImports("domain", BASE + "application", BASE + "infrastructure", BASE + "presentation",
                "org.springframework", "com.fasterxml", "tools.jackson");
    }

    @Test
    void applicationDependsOnlyOnDomain() throws IOException {
        assertNoImports("application", BASE + "infrastructure", BASE + "presentation",
                "org.springframework", "com.fasterxml", "tools.jackson");
    }

    @Test
    void infrastructureDoesNotDependOnPresentation() throws IOException {
        assertNoImports("infrastructure", BASE + "presentation");
    }

    @Test
    void presentationDoesNotDependOnInfrastructure() throws IOException {
        assertNoImports("presentation", BASE + "infrastructure");
    }

    private static void assertNoImports(String layer, String... forbidden) throws IOException {
        List<String> violations = new ArrayList<>();
        try (Stream<Path> files = Files.walk(SOURCES.resolve(layer))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                for (String line : Files.readAllLines(file)) {
                    if (!line.startsWith("import ")) continue;
                    for (String prefix : forbidden) {
                        if (line.contains(" " + prefix) || line.contains("static " + prefix)) {
                            violations.add(SOURCES.relativize(file) + ": " + line.trim());
                        }
                    }
                }
            }
        }
        assertTrue(violations.isEmpty(), "Dependências proibidas em '" + layer + "':\n" + String.join("\n", violations));
    }
}
