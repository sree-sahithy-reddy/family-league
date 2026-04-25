# TASK 01 — Foundation Setup
> Complete this fully before moving to TASK 02.
> Every subsequent task depends on what is built here.

---

## Step 1 — Rename the base package

The project was initialized with `com.example.demo`. Rename it to `com.familyleague`.

- In VS Code: right-click the `com/example/demo` folder → Refactor → Rename each level
- Or use Find & Replace across all files: replace `com.example.demo` with `com.familyleague`
- Rename the folder path in `src/main/java` and `src/test/java` to match:
  `src/main/java/com/familyleague/`
- Rename `DemoApplication.java` to `FamilyLeagueApplication.java`
- Update the class name inside the file and the `@SpringBootApplication` entry point

```java
package com.familyleague;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@EnableAsync
@EnableScheduling
public class FamilyLeagueApplication {
    public static void main(String[] args) {
        SpringApplication.run(FamilyLeagueApplication.class, args);
    }
}
```

---

## Step 2 — Replace pom.xml dependencies

Replace the contents of `pom.xml` with the following. Do not add or remove dependencies
without updating `DECISION_LOG.md`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
    </parent>

    <groupId>com.familyleague</groupId>
    <artifactId>family-league</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>family-league</name>
    <description>Family League prediction platform backend</description>

    <properties>
        <java.version>17</java.version>
        <mapstruct.version>1.5.5.Final</mapstruct.version>
        <jjwt.version>0.12.5</jjwt.version>
    </properties>

    <dependencies>
        <!-- Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Security -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>

        <!-- JPA + PostgreSQL -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- Flyway -->
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
        </dependency>

        <!-- Validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Email -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-mail</artifactId>
        </dependency>

        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>

        <!-- MapStruct -->
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
            <version>${mapstruct.version}</version>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- OpenAPI / Swagger -->
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.5.0</version>
        </dependency>

        <!-- Actuator -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>

        <!-- Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
            <!-- MapStruct + Lombok together need this annotation processor order -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <configuration>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </path>
                        <path>
                            <groupId>org.mapstruct</groupId>
                            <artifactId>mapstruct-processor</artifactId>
                            <version>${mapstruct.version}</version>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## Step 3 — Create the folder structure

Create these empty packages under `src/main/java/com/familyleague/`.
Just create a `.gitkeep` file inside each for now — they will be filled in later tasks.

```
com.familyleague
├── auth/
├── user/
├── league/
├── match/
├── prediction/
├── result/
├── leaderboard/
├── notification/
├── admin/
├── audit/
└── common/
    ├── exception/
    ├── response/
    └── config/
```

---

## Step 4 — Replace application.properties with application.yml

Delete `src/main/resources/application.properties`.
Create `src/main/resources/application.yml` with the following content.
Fill in your actual DB password where marked.

```yaml
spring:
  application:
    name: family-league

  datasource:
    url: jdbc:postgresql://localhost:5432/playersdb
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:your_password_here}
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true

  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true

  mail:
    host: ${MAIL_HOST:smtp.gmail.com}
    port: ${MAIL_PORT:587}
    username: ${MAIL_USERNAME:your_email@gmail.com}
    password: ${MAIL_PASSWORD:your_app_password}
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true

app:
  jwt:
    secret: ${JWT_SECRET:change-this-to-a-256-bit-secret-before-deploying}
    expiration-ms: 86400000       # 24 hours

  prediction:
    match-lock-offset-minutes: 60
    league-lock-offset-minutes: 240

  scheduler:
    pre-match-reminder-cron: "0 0 * * * *"
    league-lock-check-cron: "0 */15 * * * *"
    result-reminder-cron: "0 0 9 * * *"

  pagination:
    default-page-size: 10
    max-page-size: 50

springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html

logging:
  level:
    root: INFO
    com.familyleague: DEBUG
    org.hibernate.SQL: WARN
  file:
    name: logs/family-league.log
```

---

## Step 5 — Create logback-spring.xml

Create `src/main/resources/logback-spring.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>

    <springProfile name="!test">
        <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
            <encoder>
                <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
            </encoder>
        </appender>

        <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
            <file>logs/family-league.log</file>
            <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
                <fileNamePattern>logs/family-league.%d{yyyy-MM-dd}.log</fileNamePattern>
                <maxHistory>30</maxHistory>
                <totalSizeCap>1GB</totalSizeCap>
            </rollingPolicy>
            <encoder>
                <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
            </encoder>
        </appender>

        <logger name="com.familyleague" level="DEBUG" additivity="false">
            <appender-ref ref="CONSOLE"/>
            <appender-ref ref="FILE"/>
        </logger>

        <root level="INFO">
            <appender-ref ref="CONSOLE"/>
            <appender-ref ref="FILE"/>
        </root>
    </springProfile>

</configuration>
```

---

## Step 6 — Create the Flyway migration directory

Create the folder: `src/main/resources/db/migration/`

Add a placeholder file `V0__baseline.sql` with just a comment for now:

```sql
-- V0: Baseline — schema is managed by Flyway from this point forward.
-- Tables will be created in subsequent migration files.
```

---

## Step 7 — Create DECISION_LOG.md at project root

```markdown
# Decision Log

All non-obvious technical decisions are recorded here with justification.
Any deviation from copilot-instructions.md must be logged before the code is written.

---

## DL-001 — PostgreSQL over MySQL
**Date:** (fill in)
**Decision:** Use PostgreSQL as the primary datastore.
**Reason:** PostgreSQL has superior support for JSONB, better standards compliance,
and stronger support in the Spring/Hibernate ecosystem. playersdb already exists as a
PostgreSQL instance.

## DL-002 — Flyway for schema migrations
**Date:** (fill in)
**Decision:** Use Flyway with `ddl-auto: validate`.
**Reason:** `ddl-auto: update` is unpredictable in production environments — it adds
columns but never removes or renames them. Flyway gives versioned, repeatable,
auditable control over schema changes.

## DL-003 — Feature-based package structure
**Date:** (fill in)
**Decision:** Organise code by feature module (auth, league, match, etc.) not by layer.
**Reason:** Layer-based structure (controller, service, repository at root) couples
unrelated concerns. Feature modules are independently navigable and testable.
```

---

## Verification Checklist

Before marking TASK 01 complete, confirm:

- [ ] `FamilyLeagueApplication.java` exists in `src/main/java/com/familyleague/`
- [ ] No file still has `package com.example.demo`
- [ ] `pom.xml` has all dependencies listed above
- [ ] `application.yml` exists and `application.properties` is deleted
- [ ] `logback-spring.xml` exists in `src/main/resources/`
- [ ] `db/migration/V0__baseline.sql` exists
- [ ] All feature package folders exist under `com.familyleague`
- [ ] `DECISION_LOG.md` exists at project root
- [ ] `mvn clean compile` runs without errors