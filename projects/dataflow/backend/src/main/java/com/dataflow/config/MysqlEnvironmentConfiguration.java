package com.dataflow.config;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Configuration(proxyBeanMethods = false)
@Profile({"mysql", "production"})
public class MysqlEnvironmentConfiguration {
    @Bean
    static BeanFactoryPostProcessor validateMysqlEnvironment(Environment environment) {
        return beanFactory -> validate(environment);
    }

    static void validate(Environment environment) {
        List<String> requiredVariables = new ArrayList<>(
                List.of("DB_URL", "DB_USERNAME", "DB_PASSWORD")
        );
        boolean production = environment.acceptsProfiles(Profiles.of("production"));
        if (production) {
            requiredVariables.add("DB_CA_TRUSTSTORE");
            requiredVariables.add("DB_CA_TRUSTSTORE_PASSWORD");
        }

        List<String> missingVariables = requiredVariables.stream()
                .filter(name -> {
                    String value = environment.getProperty(name);
                    return value == null || value.isBlank();
                })
                .toList();
        if (!missingVariables.isEmpty()) {
            throw new IllegalStateException(
                    "Missing required MySQL configuration variables: " + String.join(", ", missingVariables)
            );
        }

        String databaseUrl = environment.getProperty("DB_URL");
        if (!databaseUrl.startsWith("jdbc:mysql://") || databaseUrl.contains("?")) {
            throw new IllegalStateException(
                    "DB_URL must be a base MySQL JDBC URL without query parameters"
            );
        }

        if (production) {
            String effectiveUrl = environment.getProperty("spring.datasource.url", "")
                    .toLowerCase(Locale.ROOT);
            String sslMode = environment.getProperty(
                    "spring.datasource.hikari.data-source-properties.sslMode", ""
            );
            if (!effectiveUrl.contains("sslmode=verify_identity")
                    || !"VERIFY_IDENTITY".equalsIgnoreCase(sslMode)) {
                throw new IllegalStateException(
                        "Production MySQL configuration must enforce sslMode=VERIFY_IDENTITY"
                );
            }
        }
    }
}
