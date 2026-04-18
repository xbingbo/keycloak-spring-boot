package io.github.xbingbo.keycloak.exception;

public enum KeycloakErrorCode {
    UNKNOWN_ERROR(1000, "未知错误"),
    CONFIG_ERROR(1001, "配置错误"),
    NETWORK_ERROR(1002, "网络通信错误"),
    JSON_PARSE_ERROR(1003, "JSON 解析错误"),

    AUTH_REQUEST_FAILED(2001, "授权请求失败"),
    TOKEN_REQUEST_FAILED(2002, "Token 获取失败"),
    TOKEN_INTROSPECTION_FAILED(2003, "Token 验证失败"),
    TOKEN_EXPIRED(2004, "Token 已过期"),
    TOKEN_INVALID(2005, "Token 无效"),

    JWK_FETCH_FAILED(3001, "JWK 拉取失败"),
    JWK_VERIFICATION_FAILED(3002, "签名验证失败"),
    ID_TOKEN_INVALID(3003, "ID Token 无效"),
    ID_TOKEN_MISSING(3004, "ID Token 缺失"),

    USERINFO_REQUEST_FAILED(4001, "用户信息获取失败"),
    LOGOUT_FAILED(5001, "登出失败");
    private final int code;
    private final String message;

    KeycloakErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
