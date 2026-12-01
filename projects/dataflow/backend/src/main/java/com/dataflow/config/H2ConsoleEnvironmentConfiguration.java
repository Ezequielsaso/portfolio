package com.dataflow.config;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

@Configuration(proxyBeanMethods = false)
@Profile({"mysql", "production"})
public class H2ConsoleEnvironmentConfiguration {
    @Bean
    static BeanFactoryPostProcessor requireH2ConsoleDisabled(Environment environment) {
        return beanFactory -> validate(environment);
    }

    static void validate(Environment environment) {
        if (environment.getProperty("spring.h2.console.enabled", Boolean.class, false)) {
            throw new IllegalStateException(
                    "H2 Console may only be enabled with the development profile"
            );
        }
    }
}
