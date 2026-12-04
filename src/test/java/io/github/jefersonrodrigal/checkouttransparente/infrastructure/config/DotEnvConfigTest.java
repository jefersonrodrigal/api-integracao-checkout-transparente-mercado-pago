package io.github.jefersonrodrigal.checkouttransparente.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Garante que um arquivo no formato do .env.exemplo é lido pelo spring.config.import. */
class DotEnvConfigTest {

    @Configuration
    @EnableConfigurationProperties(MercadoPagoProperties.class)
    static class Config {
    }

    @Test
    void applicationYamlImportsDotEnv() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/application.yaml")) {
            String yaml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(yaml.contains("import: optional:file:.env[.properties]"), yaml);
        }
    }

    @Test
    void readsCredentialsFromDotEnvFormat(@TempDir Path dir) throws Exception {
        Path env = dir.resolve(".env");
        Files.writeString(env, """
                # comentário
                MP_ACCESS_TOKEN=APP_USR-1-010101-abc-2
                """);

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(Config.class)
                .web(WebApplicationType.NONE)
                .run("--spring.config.name=nao-existe",
                        "--spring.config.import=optional:file:" + env.toAbsolutePath() + "[.properties]",
                        "--mercadopago.access-token=${MP_ACCESS_TOKEN:}")) {
            MercadoPagoProperties props = ctx.getBean(MercadoPagoProperties.class);
            assertEquals("APP_USR-1-010101-abc-2", props.accessToken());
        }
    }
}
