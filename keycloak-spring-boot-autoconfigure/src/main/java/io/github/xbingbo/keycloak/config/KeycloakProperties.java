package io.github.xbingbo.keycloak.config;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 相关配置
 */
@ConfigurationProperties(prefix = "keycloak")
public class KeycloakProperties {
    private String realmUrl;
    private String clientId;
    private String clientSecret;
    private String redirectUri;

    public String getRealmUrl() {
        return realmUrl;
    }

    public void setRealmUrl(String realmUrl) {
        this.realmUrl = realmUrl;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getRedirectUri() {
        return redirectUri;
    }

    public void setRedirectUri(String redirectUri) {
        this.redirectUri = redirectUri;
    }

    public String authorizationEndpoint() {
        return realmUrl + "/protocol/openid-connect/auth";
    }

    public String tokenEndpoint() {
        return realmUrl + "/protocol/openid-connect/token";
    }

    public String introspectEndpoint() {
        return realmUrl + "/protocol/openid-connect/token/introspect";
    }

    public String userInfoEndpoint() {
        return realmUrl + "/protocol/openid-connect/userinfo";
    }

    public String endSessionEndpoint() {
        return realmUrl + "/protocol/openid-connect/logout";
    }

    public String jwksUri() {
        return realmUrl + "/protocol/openid-connect/certs";
    }

    public String buildAuthorizationUrl(String state, String nonce) {
        StringBuilder sb = new StringBuilder();
        sb.append(authorizationEndpoint())
                .append("?response_type=code")
                .append("&client_id=")
                .append(URLEncoder.encode(clientId, StandardCharsets.UTF_8))
                .append("&scope=")
                .append(URLEncoder.encode("openid profile email", StandardCharsets.UTF_8))
                .append("&redirect_uri=")
                .append(URLEncoder.encode(redirectUri, StandardCharsets.UTF_8));
        if (state != null)
            sb.append("&state=").append(URLEncoder.encode(state, StandardCharsets.UTF_8));
        if (nonce != null)
            sb.append("&nonce=").append(URLEncoder.encode(nonce, StandardCharsets.UTF_8));
        return sb.toString();
    }
}
