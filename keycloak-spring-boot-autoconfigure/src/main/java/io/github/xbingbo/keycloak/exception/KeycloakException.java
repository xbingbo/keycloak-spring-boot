package io.github.xbingbo.keycloak.exception;

public class KeycloakException extends RuntimeException {
    public KeycloakException(String message) {
        super(message);
    }

    public KeycloakException(String message, Throwable cause) {
        super(message, cause);
    }

    public KeycloakException(KeycloakErrorCode code) {
        super(code.getMessage());
    }

    public KeycloakException(KeycloakErrorCode code, Throwable cause) {
        super(code.getMessage(), cause);
    }
}
