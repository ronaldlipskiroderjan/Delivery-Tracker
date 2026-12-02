package com.Delivery.Tracker.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.StandardEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

class JwtConfigurationTest {

    @Test
    void requiresConfiguredKeyOutsideLocalProfile() {
        contextRunner().run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).hasStackTraceContaining("Could not resolve placeholder 'JWT_KEY'");
        });
    }

    @Test
    void acceptsConfiguredKeyOutsideLocalProfile() {
        contextRunner().withPropertyValues("JWT_KEY=jwt-configuration-test-key-with-enough-bytes")
                .run(context -> assertThat(context).hasSingleBean(TokenProvider.class));
    }

    @Test
    void allowsLocalProfileWithoutConfiguredKey() {
        contextRunner("local").run(context -> assertThat(context).hasSingleBean(TokenProvider.class));
    }

    private ApplicationContextRunner contextRunner(String... profiles) {
        return new ApplicationContextRunner()
                .withInitializer(context -> {
                    var environment = context.getEnvironment();
                    environment.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
                    environment.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
                    environment.setActiveProfiles(profiles);
                    new ConfigDataApplicationContextInitializer().initialize(context);
                })
                .withConfiguration(AutoConfigurations.of(PropertyPlaceholderAutoConfiguration.class))
                .withUserConfiguration(TokenProvider.class);
    }
}
