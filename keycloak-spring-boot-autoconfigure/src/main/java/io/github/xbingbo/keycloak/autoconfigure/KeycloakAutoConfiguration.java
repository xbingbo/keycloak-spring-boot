package io.github.xbingbo.keycloak.autoconfigure;

import io.github.xbingbo.keycloak.client.KeycloakClient;
import io.github.xbingbo.keycloak.config.KeycloakProperties;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 自动配置
 */
@AutoConfiguration
@ConditionalOnClass(
        value = {ConfigurableJWTProcessor.class, SignedJWT.class, CloseableHttpClient.class})
@ConditionalOnProperty(
        prefix = "keycloak",
        name = {"client-id", "client-secret"})
@EnableConfigurationProperties(KeycloakProperties.class)
public class KeycloakAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(KeycloakAutoConfiguration.class);

    /**
     * 创建Keycloak客户端
     */
    @Bean
    @ConditionalOnMissingBean
    public KeycloakClient keycloakClient(KeycloakProperties properties) {
        KeycloakClient keycloakClient = new KeycloakClient(properties);
        log.info("[keycloak] keycloak client initialized with realm url {}", properties.getRealmUrl());
        return keycloakClient;
    }
}
