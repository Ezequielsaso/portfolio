package com.dataflow.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MysqlEnvironmentConfigurationTest {
    @Test
    void rejectsMysqlProfileWhenDatabaseVariablesAreMissing() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("mysql");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> MysqlEnvironmentConfiguration.validate(environment)
        );

        assertTrue(exception.getMessage().contains("DB_URL"));
        assertTrue(exception.getMessage().contains("DB_USERNAME"));
        assertTrue(exception.getMessage().contains("DB_PASSWORD"));
    }

    @Test
    void rejectsProductionProfileWhenCaTruststoreVariablesAreMissing() {
        MockEnvironment environment = validMysqlEnvironment("mysql", "production");
        environment.setProperty("DB_CA_TRUSTSTORE", "");
        environment.setProperty("DB_CA_TRUSTSTORE_PASSWORD", "");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> MysqlEnvironmentConfiguration.validate(environment)
        );

        assertTrue(exception.getMessage().contains("DB_CA_TRUSTSTORE"));
        assertTrue(exception.getMessage().contains("DB_CA_TRUSTSTORE_PASSWORD"));
    }

    @Test
    void rejectsDatabaseUrlThatCouldOverrideProfileTlsSettings() {
        MockEnvironment environment = validMysqlEnvironment("mysql");
        environment.setProperty("DB_URL", "jdbc:mysql://localhost:3306/dataflow?sslMode=DISABLED");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> MysqlEnvironmentConfiguration.validate(environment)
        );

        assertTrue(exception.getMessage().contains("without query parameters"));
    }

    @Test
    void rejectsProductionUrlOverrideThatDisablesIdentityVerification() {
        MockEnvironment environment = validMysqlEnvironment("mysql", "production");
        environment.setProperty(
                "spring.datasource.url",
                "jdbc:mysql://mysql:3306/dataflow?sslMode=DISABLED"
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> MysqlEnvironmentConfiguration.validate(environment)
        );

        assertTrue(exception.getMessage().contains("VERIFY_IDENTITY"));
    }

    @Test
    void acceptsRequiredVariablesAndBaseDatabaseUrl() {
        MockEnvironment environment = validMysqlEnvironment("mysql");

        assertDoesNotThrow(() -> MysqlEnvironmentConfiguration.validate(environment));
    }

    @Test
    void acceptsProductionConfigurationWhenTlsIdentityVerificationIsEnforced() {
        MockEnvironment environment = validMysqlEnvironment("mysql", "production");

        assertDoesNotThrow(() -> MysqlEnvironmentConfiguration.validate(environment));
    }

    private MockEnvironment validMysqlEnvironment(String... profiles) {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles(profiles);
        environment.setProperty("DB_URL", "jdbc:mysql://mysql:3306/dataflow");
        environment.setProperty("DB_USERNAME", UUID.randomUUID().toString());
        environment.setProperty("DB_PASSWORD", UUID.randomUUID().toString());
        if (environment.acceptsProfiles(org.springframework.core.env.Profiles.of("production"))) {
            environment.setProperty("DB_CA_TRUSTSTORE", "file:/run/secrets/mysql-truststore.p12");
            environment.setProperty("DB_CA_TRUSTSTORE_PASSWORD", UUID.randomUUID().toString());
            environment.setProperty(
                    "spring.datasource.url",
                    "jdbc:mysql://mysql:3306/dataflow?sslMode=VERIFY_IDENTITY&serverTimezone=UTC"
            );
            environment.setProperty(
                    "spring.datasource.hikari.data-source-properties.sslMode",
                    "VERIFY_IDENTITY"
            );
        }
        return environment;
    }
}
