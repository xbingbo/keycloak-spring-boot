# keycloak-spring-boot

`keycloak-spring-boot` 是一个独立的 Spring Boot Keycloak 集成 SDK，提供：

- `keycloak-spring-boot-starter`：业务应用直接引入
- `keycloak-spring-boot-autoconfigure`：自动装配实现（由 starter 间接引入）

## Maven 坐标

```xml
<dependency>
    <groupId>io.github.xbingbo</groupId>
    <artifactId>keycloak-spring-boot-starter</artifactId>
    <version>0.1.0</version>
</dependency>
```

## 配置

```yaml
keycloak:
  realm-url: http://127.0.0.1:8080/realms/master
  client-id: client-id-test
  client-secret: client-secret-test
  redirect-uri: http://127.0.0.1:8004/sso/callback
```

## 使用示例

```java
package com.ibingbo.demo;

import client.io.github.ibingbo.keycloak.KeycloakClient;
import jakarta.annotation.Resource;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@SpringBootApplication
@RestController
public class DemoApplication {

    @Resource
    private KeycloakClient keycloakClient;

    public static void main(String[] args) throws IOException {
        SpringApplication.run(DemoApplication.class, args);
    }

    @GetMapping("/login/url")
    public Object loginUrl() {
        return this.keycloakClient.authorizationUrl("state", "nonce");
    }
}
```

## 本地构建

```bash
mvn clean compile
```

## 发布到 Central

```bash
export GPG_TTY=$(tty)
export MAVEN_GPG_PASSPHRASE=******
mvn clean deploy -DskipTests -Dgpg.keyname=<YOUR_GPG_KEY_ID>
```
