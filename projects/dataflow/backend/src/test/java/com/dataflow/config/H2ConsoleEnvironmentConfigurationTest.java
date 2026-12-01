package com.dataflow.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2ConsoleEnvironmentConfigurationTest {
    @Test
    void applicationContextFailsIfExternalPropertyEnablesConsoleInProduction() {
        new ApplicationContextRunner()
                .withUserConfiguration(H2ConsoleEnvironmentConfiguration.class)
                .withInitializer(context -> context.getEnvironment().setActiveProfiles("production"))
                .withPropertyValues("spring.h2.console.enabled=true")
                .run(context -> assertThat(context)
                        .hasFailed()
                        .getFailure()
                        .isInstanceOf(IllegalStateException.class));
    }

    @Test
    void rejectsExternalH2ConsoleEnablementInMysqlProfile() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("mysql");
        environment.setProperty("spring.h2.console.enabled", "true");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> H2ConsoleEnvironmentConfiguration.validate(environment)
        );

        assertTrue(exception.getMessage().contains("development profile"));
    }

    @Test
    void rejectsExternalH2ConsoleEnablementInProductionProfile() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("production");
        environment.setProperty("spring.h2.console.enabled", "true");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> H2ConsoleEnvironmentConfiguration.validate(environment)
        );

        assertTrue(exception.getMessage().contains("development profile"));
    }

    @Test
    void allowsH2ConsoleToRemainDisabledOutsideDevelopment() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("production");
        environment.setProperty("spring.h2.console.enabled", "false");

        assertDoesNotThrow(() -> H2ConsoleEnvironmentConfiguration.validate(environment));
    }
}
