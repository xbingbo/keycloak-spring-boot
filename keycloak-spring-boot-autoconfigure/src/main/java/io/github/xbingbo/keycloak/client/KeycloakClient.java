package io.github.xbingbo.keycloak.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.xbingbo.keycloak.config.KeycloakProperties;
import io.github.xbingbo.keycloak.model.IntrospectResponse;
import io.github.xbingbo.keycloak.model.TokenResponse;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.JWSKeySelector;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;

import java.net.URL;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.message.BasicNameValuePair;

public class KeycloakClient {
    private final KeycloakProperties properties;
    private final ObjectMapper mapper = new ObjectMapper();

    // JWT processor for verification (lazy init)
    private volatile ConfigurableJWTProcessor<SecurityContext> jwtProcessor;

    public KeycloakClient(KeycloakProperties properties) {
        this.properties = properties;
    }

    /**
     * 构造登录跳转 URL
     */
    public String authorizationUrl(String state, String nonce) {
        return properties.buildAuthorizationUrl(state, nonce);
    }

    /**
     * 用 authorization code 交换 token
     */
    public TokenResponse exchangeCode(String code) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(properties.tokenEndpoint());
            List<BasicNameValuePair> params = new ArrayList<>();
            params.add(new BasicNameValuePair("grant_type", "authorization_code"));
            params.add(new BasicNameValuePair("code", code));
            params.add(new BasicNameValuePair("redirect_uri", properties.getRedirectUri()));
            params.add(new BasicNameValuePair("client_id", properties.getClientId()));
            params.add(new BasicNameValuePair("client_secret", properties.getClientSecret()));
            post.setEntity(new UrlEncodedFormEntity(params, java.nio.charset.StandardCharsets.UTF_8));

            try (ClassicHttpResponse resp = client.executeOpen(null, post, null)) {
                String body = EntityUtils.toString(resp.getEntity());
                if (resp.getCode() >= 200 && resp.getCode() < 300) {
                    return mapper.readValue(body, TokenResponse.class);
                } else {
                    throw new RuntimeException("Token endpoint error: " + resp.getCode() + " " + body);
                }
            }
        }
    }

    /**
     * 远程 introspect token
     */
    public IntrospectResponse introspectToken(String accessToken) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(properties.introspectEndpoint());
            List<BasicNameValuePair> params = new ArrayList<>();
            params.add(new BasicNameValuePair("token", accessToken));
            params.add(new BasicNameValuePair("client_id", properties.getClientId()));
            params.add(new BasicNameValuePair("client_secret", properties.getClientSecret()));
            post.setEntity(new UrlEncodedFormEntity(params, java.nio.charset.StandardCharsets.UTF_8));

            try (ClassicHttpResponse resp = client.executeOpen(null, post, null)) {
                String body = EntityUtils.toString(resp.getEntity());
                if (resp.getCode() >= 200 && resp.getCode() < 300) {
                    return mapper.readValue(body, IntrospectResponse.class);
                } else {
                    throw new RuntimeException("Introspect endpoint error: " + resp.getCode() + " " + body);
                }
            }
        }
    }

    /**
     * 请求 userinfo endpoint
     */
    public Map<String, Object> userInfo(String accessToken) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet get = new HttpGet(properties.userInfoEndpoint());
            get.addHeader("Authorization", "Bearer " + accessToken);

            try (ClassicHttpResponse resp = client.executeOpen(null, get, null)) {
                String body = EntityUtils.toString(resp.getEntity());
                if (resp.getCode() >= 200 && resp.getCode() < 300) {
                    return mapper.readValue(body, Map.class);
                } else {
                    throw new RuntimeException("Userinfo endpoint error: " + resp.getCode() + " " + body);
                }
            }
        }
    }

    /**
     * 构造 logout URL (end_session_endpoint)
     */
    public String endSessionUrl(String idTokenHint, String postLogoutRedirectUri) {
        StringBuilder sb = new StringBuilder();
        sb.append(properties.endSessionEndpoint());
        boolean first = true;
        if (idTokenHint != null) {
            sb.append(first ? "?" : "&");
            first = false;
            sb.append("id_token_hint=").append(urlEncode(idTokenHint));
        }
        if (postLogoutRedirectUri != null) {
            sb.append(first ? "?" : "&");
            first = false;
            sb.append("post_logout_redirect_uri=").append(urlEncode(postLogoutRedirectUri));
        }
        return sb.toString();
    }

    private String urlEncode(String v) {
        return java.net.URLEncoder.encode(v, java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * 解析并验证 id_token（使用 JWKS）
     */
    public Map<String, Object> parseAndVerifyIdToken(String idToken) throws Exception {
        ensureJwtProcessor();
        SignedJWT signedjwt = SignedJWT.parse(idToken);
        JWTClaimsSet claims = jwtProcessor.process(signedjwt, null);
        Object expObj = claims.getClaim("exp");
        if (expObj instanceof Number) {
            long exp = ((Number) expObj).longValue();
            if (Instant.now().getEpochSecond() > exp) throw new RuntimeException("ID Token expired");
        }
        return claims.getClaims();
    }

    public Map<String, Object> parseIdToken(String idToken) throws Exception {
        SignedJWT signedjwt = SignedJWT.parse(idToken);
        return signedjwt.getJWTClaimsSet().getClaims();
    }

    private synchronized void ensureJwtProcessor() throws Exception {
        if (this.jwtProcessor != null) {
            return;
        }
        URL jwksurl = new URL(properties.jwksUri());

        JWKSource<SecurityContext> jwkSource =
                JWKSourceBuilder.create(jwksurl).cache(true).rateLimited(true).retrying(true).build();

        JWSKeySelector<SecurityContext> keySelector =
                new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, jwkSource);

        ConfigurableJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
        processor.setJWSKeySelector(keySelector);

        this.jwtProcessor = processor;
    }
}
