# Spring Boot: паттерны структуры

Референс: `java-project-99` (Spring Boot 4.x, Java 25, JPA, MapStruct, Lombok, Security/JWT).
Адаптировано под текущий проект: пакет `hexlet.code.app`, путь `app/src/main/java`, Spring Boot 4.1.3, Java 25.

## 1. build.gradle.kts

Текущая база проекта:

```kotlin
plugins {
    java
    id("org.springframework.boot") version "4.1.3"
    id("io.spring.dependency-management") version "1.1.7"
    id("gg.jte.gradle") version "3.2.5"
}

group = "hexlet.code"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("gg.jte:jte-spring-boot-starter-4:3.2.5")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

jte {
    generate()
    binaryStaticContent = true
}

tasks.withType<Test> {
    useJUnitPlatform()
}
```

Типовые добавления под фичу (добавляй только то, что реально нужно, и обновляй `app/HELP.md`):

```kotlin
dependencies {
    // Web / REST
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    // JPA / БД
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("com.h2database:h2")
    runtimeOnly("org.postgresql:postgresql")

    // Валидация
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Security / JWT
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")

    // Dev
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // Lombok
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")

    // MapStruct + JsonNullable
    implementation("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")
    testAnnotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")
    implementation("org.openapitools:jackson-databind-nullable:0.2.13")

    // OpenAPI (если согласовано в Plan)
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1")

    // Тесты
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("net.javacrumbs.json-unit:json-unit-assertj:6.4.0")
    testImplementation("org.instancio:instancio-junit:6.2.1")
}
```

Notes:
- Версии новых зависимостей сверяй с актуальными или с уже используемыми в проекте; не выдумывай.
- Sentry, Sonar, JaCoCo, Checkstyle, Spotless — не тащить автоматически; только если это явно согласовано в Plan.
- После добавления стартера допиши ссылки на документацию в `app/HELP.md` (русский текст — после `---`).

## 2. Точка входа

```java
package hexlet.code.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class AppApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args);
    }
}
```

`@EnableJpaAuditing` нужен только если используешь `@CreatedDate` / `@LastModifiedDate`.

## 3. model — сущности

`BaseEntity`:

```java
package hexlet.code.app.model;

public interface BaseEntity {
    Long getId();
}
```

`ExtendedEqualsAndHashCode` — корректные `equals`/`hashCode` для Hibernate-прокси:

```java
package hexlet.code.app.model;

import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;

@Getter
@Setter
public abstract class ExtendedEqualsAndHashCode implements BaseEntity {
    @Override
    public final boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null) {
            return false;
        }

        Class<?> oEffectiveClass = object instanceof HibernateProxy
                ? ((HibernateProxy) object).getHibernateLazyInitializer().getPersistentClass()
                : object.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass()
                : this.getClass();

        if (thisEffectiveClass != oEffectiveClass) {
            return false;
        }

        BaseEntity that = (BaseEntity) object;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
```

Сущность:

```java
package hexlet.code.app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(name = "books", uniqueConstraints = @UniqueConstraint(columnNames = "name"))
public class Book extends ExtendedEqualsAndHashCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

Правила:
- Таблицы — во множественном числе, `snake_case` (`books`, `book_tags`).
- Уникальность — через `@Table(uniqueConstraints = ...)` и/или `@Column(unique = true, nullable = false)`.
- Связи — `FetchType.LAZY`, коллекции `@ManyToMany` / `@OneToMany` с `@BatchSize` при необходимости.
- `LocalDateTime` для timestamp, `LocalDate` для дат без времени.
- Секретные поля (`passwordDigest`) — `@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)`.
- Для пользователя в Security: `public class User extends ExtendedEqualsAndHashCode implements UserDetails` с `getUsername() -> email`, `getPassword() -> passwordDigest`.

## 4. dto — DTO по сценариям

Пакет `hexlet.code.app.dto.<entity>` (например `dto.book`). Используй Lombok `@Getter @Setter`.

- `BookDTO` — ответ API.
- `BookCreateDTO` — создание, с `jakarta.validation` (`@NotBlank`, `@NotNull`, `@Size`, `@Email`).
- `BookPatchDTO` — частичное обновление, поля `JsonNullable<T>`, `@JsonAlias` для совместимости имён.
- `BookParamsDTO` — фильтры списка.
- `UserAuthDTO` — логин.

Примеры:

```java
package hexlet.code.app.dto.book;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookDTO {
    private Long id;
    private String name;
    private String description;
    @JsonProperty("owner_id")
    private Long ownerId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
```

```java
package hexlet.code.app.dto.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookCreateDTO {
    @NotBlank
    @Size(min = 1, max = 255)
    private String name;

    private String description;
}
```

```java
package hexlet.code.app.dto.book;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.openapitools.jackson.nullable.JsonNullable;

@Getter
@Setter
public class BookPatchDTO {
    @JsonAlias("title")
    @Size(min = 1)
    private JsonNullable<String> name;

    @JsonAlias("content")
    private JsonNullable<String> description;
}
```

```java
package hexlet.code.app.dto.book;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookParamsDTO {
    private String nameCont;
    private Long ownerId;
}
```

Правила:
- Не отдавай сущности наружу, если есть DTO-слой.
- `@JsonProperty` — если JSON-контракт отличается от Java-имени (`assignee_id`, `taskLabelIds`).
- `@JsonFormat` — для дат в ответах.
- `@JsonAlias` — если клиент может прислать старое/альтернативное имя.

## 5. mapper — MapStruct

Общие мапперы:

```java
package hexlet.code.app.mapper;

import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.openapitools.jackson.nullable.JsonNullable;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface JsonNullableMapper {
    default <T> JsonNullable<T> wrap(T entity) {
        return JsonNullable.of(entity);
    }

    default <T> T unwrap(JsonNullable<T> jsonNullable) {
        return jsonNullable == null ? null : jsonNullable.orElse(null);
    }

    @Condition
    default <T> boolean isPresent(JsonNullable<T> nullable) {
        return nullable != null && nullable.isPresent();
    }
}
```

```java
package hexlet.code.app.mapper;

import hexlet.code.app.model.BaseEntity;
import jakarta.persistence.EntityManager;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.TargetType;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public abstract class ReferenceMapper {
    @Autowired
    private EntityManager entityManager;

    public <T extends BaseEntity> T toEntity(Long id, @TargetType Class<T> entityClass) {
        return id != null ? entityManager.find(entityClass, id) : null;
    }
}
```

Простой маппер:

```java
@Mapper(
        uses = {ReferenceMapper.class, JsonNullableMapper.class},
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface LabelMapper {
    LabelDTO toDTO(Label label);
    Label toEntity(LabelCreateDTO dto);
    void update(LabelPatchDTO dto, @MappingTarget Label label);
}
```

Маппер со связями (abstract class, если нужны репозитории):

```java
@Mapper(
        uses = {ReferenceMapper.class, JsonNullableMapper.class},
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public abstract class TaskMapper {
    @Autowired
    protected TaskStatusRepository taskStatusRepository;

    @Mapping(target = "taskStatusSlug", source = "taskStatus.slug")
    @Mapping(target = "assigneeId", source = "assignee.id")
    public abstract TaskDTO toDTO(Task task);

    @Mapping(target = "taskStatus", source = "taskStatus", qualifiedByName = "slugToTaskStatus")
    @Mapping(target = "assignee", source = "assigneeId")
    @Mapping(target = "createdAt", ignore = true)
    public abstract Task toEntity(TaskCreateDTO dto);

    @Mapping(target = "taskStatus", source = "taskStatus", qualifiedByName = "slugToTaskStatus")
    public abstract void update(TaskPatchDTO dto, @MappingTarget Task task);

    @Named("slugToTaskStatus")
    protected TaskStatus slugToTaskStatus(String slug) {
        if (slug == null) {
            return null;
        }
        return taskStatusRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Slug \"" + slug + "\" not found."));
    }
}
```

## 6. repository и specification

```java
package hexlet.code.app.repository;

import hexlet.code.app.model.Book;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {
    @EntityGraph(attributePaths = {"owner"})
    Optional<Book> findByName(String name);

    boolean existsByOwnerId(Long ownerId);
}
```

- `JpaRepository` — базовый CRUD.
- `JpaSpecificationExecutor` — если нужны фильтры списка.
- `@EntityGraph` — против N+1 на связях, которые точно нужны в ответе.
- Наследуй `findAll(Specification, Pageable)` и `findById` с `@EntityGraph` при необходимости.

Спецификация:

```java
package hexlet.code.app.specification;

import hexlet.code.app.dto.book.BookParamsDTO;
import hexlet.code.app.model.Book;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class BookSpecification {
    public Specification<Book> build(BookParamsDTO params) {
        return withNameCont(params.getNameCont())
                .and(withOwnerId(params.getOwnerId()));
    }

    private Specification<Book> withNameCont(String nameCont) {
        return (root, query, cb) -> nameCont == null
                ? cb.conjunction()
                : cb.like(cb.lower(root.get("name")), "%" + nameCont.toLowerCase() + "%");
    }

    private Specification<Book> withOwnerId(Long ownerId) {
        return (root, query, cb) -> ownerId == null
                ? cb.conjunction()
                : cb.equal(root.get("owner").get("id"), ownerId);
    }
}
```

## 7. service

Интерфейс:

```java
package hexlet.code.app.service;

import java.util.List;

public interface CRUDService<T, X, Y, Z> {
    default List<T> index() {
        return index(0, Integer.MAX_VALUE);
    }

    default List<T> index(int page, int size) {
        throw new UnsupportedOperationException("Method not implemented yet");
    }

    default List<T> index(Z params, int page, int size) {
        return index(page, size);
    }

    T findById(Long id);
    T create(X data);
    T update(Y data, Long id);
    void delete(Long id);
}
```

Реализация:

```java
package hexlet.code.app.service;

import hexlet.code.app.dto.book.*;
import hexlet.code.app.exception.ResourceAlreadyExistException;
import hexlet.code.app.exception.ResourceNotFoundException;
import hexlet.code.app.mapper.BookMapper;
import hexlet.code.app.repository.BookRepository;
import hexlet.code.app.specification.BookSpecification;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class BookService implements CRUDService<BookDTO, BookCreateDTO, BookPatchDTO, BookParamsDTO> {
    private final BookRepository bookRepository;
    private final BookSpecification bookSpecification;
    private final BookMapper bookMapper;

    public BookService(
            BookRepository bookRepository,
            BookSpecification bookSpecification,
            BookMapper bookMapper
    ) {
        this.bookRepository = bookRepository;
        this.bookSpecification = bookSpecification;
        this.bookMapper = bookMapper;
    }

    @Override
    public List<BookDTO> index(BookParamsDTO params, int page, int size) {
        var safePage = Math.max(0, page - 1);
        var books = bookRepository.findAll(
                bookSpecification.build(params),
                PageRequest.of(safePage, size)
        );
        return books.map(bookMapper::toDTO).toList();
    }

    @Override
    public BookDTO findById(Long id) {
        return bookRepository.findById(id)
                .map(bookMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Book with id " + id + " not found"));
    }

    @Override
    public BookDTO create(BookCreateDTO data) {
        if (bookRepository.findByName(data.getName()).isPresent()) {
            throw new ResourceAlreadyExistException("Book with name \"" + data.getName() + "\" already exists");
        }
        var book = bookMapper.toEntity(data);
        return bookMapper.toDTO(bookRepository.save(book));
    }

    @Override
    public BookDTO update(BookPatchDTO data, Long id) {
        var book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book with id " + id + " not found"));
        bookMapper.update(data, book);
        return bookMapper.toDTO(bookRepository.save(book));
    }

    @Override
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book with id " + id + " not found");
        }
        bookRepository.deleteById(id);
    }
}
```

Правила:
- `@Service` + `@Transactional` на классе (или `org.springframework.transaction.annotation.Transactional`).
- Constructor injection, поля `private final`.
- Исключения доменные: `ResourceNotFoundException`, `ResourceAlreadyExistException`.
- Пагинация: определи и зафиксируй, 1-based или 0-based `page`; в примере выше API принимает 1-based (`page - 1` для `PageRequest`).
- Проверка уникальности — до `save`, с понятным сообщением.

## 8. REST-контроллер

Пакет `hexlet.code.app.api.controller`, префикс `/api/...`:

```java
package hexlet.code.app.api.controller;

import hexlet.code.app.dto.book.*;
import hexlet.code.app.service.BookService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RequestMapping("/api/books")
@RestController
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<List<BookDTO>> index(
            BookParamsDTO params,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var list = bookService.index(params, page, size);
        return ResponseEntity.ok()
                .header("X-total-Count", String.valueOf(list.size()))
                .body(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> show(@PathVariable Long id) {
        return ResponseEntity.ok().body(bookService.findById(id));
    }

    @PostMapping
    public ResponseEntity<BookDTO> create(@Valid @RequestBody BookCreateDTO data) {
        var dto = bookService.create(data);
        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(dto.getId())
                .toUri();
        return ResponseEntity.created(location).body(dto);
    }

    @RequestMapping(value = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public ResponseEntity<BookDTO> update(@PathVariable Long id, @Valid @RequestBody BookPatchDTO data) {
        return ResponseEntity.ok().body(bookService.update(data, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

- `201 Created` + `Location` на создание.
- `PUT` и `PATCH` — на один метод, если семантика совпадает с patch-DTO.
- `204 No Content` на удаление.
- `@Valid` на телах запросов.
- Авторизация: `@PreAuthorize("@userUtils.isCurrentUser(#id)")` или правила в `SecurityConfig`.
- Для логина — отдельный `AuthController` в `api/controller`.

## 9. exception и handler

```java
package hexlet.code.app.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

public class ResourceAlreadyExistException extends RuntimeException {
    public ResourceAlreadyExistException(String message) {
        super(message);
    }
}
```

`@RestControllerAdvice` для API:

```java
package hexlet.code.app.handler;

import hexlet.code.app.exception.ResourceAlreadyExistException;
import hexlet.code.app.exception.ResourceNotFoundException;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionsHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        log.warn("Validation failed: {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", "Invalid request data", "details", errors.toString()));
    }

    @ExceptionHandler(ResourceAlreadyExistException.class)
    public ResponseEntity<Map<String, String>> handleConflict(ResourceAlreadyExistException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, String>> handleAuth(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid email or password"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception ex) {
        log.error("Server error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Internal server error"));
    }
}
```

Для JTE-страниц:
- либо отдельный `@ControllerAdvice` с `@ExceptionHandler`, возвращающий имя страницы ошибки и статус;
- либо обработка ошибок в веб-контроллере (404 → страница/статус).
- Не отдавай стектрейсы и внутренние сообщения пользователю.

## 10. config, security, utils

Схема для stateless REST с JWT (из `java-project-99`):

- `EncodersConfig`: `BCryptPasswordEncoder`, `JwtEncoder` (RSA private key), `JwtDecoder` (RSA public key).
- `RSAKeyProperties` — `@Component @ConfigurationProperties(prefix = "rsa")`, ключи из файла/ресурса.
- `JWTUtils` — генерация токена; **лучше subject = user id**, а не email (в референсе email — известный долг).
- `UserUtils` — `getCurrentUser()`, `isCurrentUser(Long id)` через `SecurityContextHolder`.
- `CustomUserDetailsService` — `UserDetailsService` по email.
- `SecurityConfig`:
  - `@Configuration @EnableWebSecurity @EnableMethodSecurity`;
  - `csrf(AbstractHttpConfigurer::disable)` — **только** для stateless REST с JWT;
  - `.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))`;
  - `.oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.decoder(decoder)))`;
  - CORS из `app.cors.allowed-origins`, без `*` + credentials;
  - `permitAll()` только для действительно публичных путей (логин, регистрация, health/swagger при необходимости).
  - H2-консоль и `/swagger-ui/**` — только dev, не prod.

Для JTE-приложения с сессиями:
- **не выключай CSRF**; добавь скрытый `_csrf` в POST-формы;
- используй `formLogin`/`logout` или собственную страницу логина;
- сессия `IF_REQUIRED`;
- правила `authorizeHttpRequests` под свои страницы.

Initializer'ы (dev/test):

```java
@Component
public class LabelInitializer implements CommandLineRunner {
    private final LabelRepository labelRepository;

    public LabelInitializer(LabelRepository labelRepository) {
        this.labelRepository = labelRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (labelRepository.count() > 0) {
            return;
        }
        // заполнить справочник
    }
}
```

- Всегда идемпотентно (`count() > 0`, `findBy...isEmpty()`).
- Не хардкодь дефолтного админа/пароль в prod; dev-seed — только под профилем `dev`.
- `DataGenerator` из референса с `hexlet@example.com / qwerty` — только dev-пример, не тащить в prod.

## 11. application*.yaml

Профили:
- `application.yaml` — общие настройки.
- `application-dev.yaml` — H2, `ddl-auto: update`, H2-консоль, JTE dev mode, `debug: false` (или осознанно).
- `application-prod.yaml` — PostgreSQL из env, `ddl-auto: validate` (или Flyway, если согласовано), `server.error.include-stacktrace: never`, JTE precompiled, ключи из файла/env.
- `application-test.yaml` — H2 in-memory, `ddl-auto: create-drop`, тестовые ключи/настройки.

Пример:

```yaml
# application-dev.yaml
spring:
  datasource:
    url: jdbc:h2:mem:dev
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  h2:
    console:
      enabled: true
      path: /h2-console

gg:
  jte:
    development-mode: true

debug: false
```

```yaml
# application-prod.yaml
spring:
  datasource:
    url: ${JDBC_DATABASE_URL}
    username: ${JDBC_DATABASE_USERNAME}
    password: ${JDBC_DATABASE_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

server:
  error:
    include-stacktrace: never

gg:
  jte:
    development-mode: false
    use-precompiled-templates: true

rsa:
  private-key: file:/app/.secrets/jwt_private_key
  public-key: file:/app/.secrets/jwt_public_key
```

- `gg.jte.development-mode: true` — только dev/test; в prod `use-precompiled-templates: true`.
- Секреты — env или `.secrets/` (каталог в `.gitignore`).
- Не оставляй `debug: true` и `show-sql: true` в prod.

## 12. Тесты

Зависимости: `spring-boot-starter-test`, `spring-boot-starter-webmvc-test`, `spring-security-test`, `spring-boot-starter-data-jpa-test`, опционально `json-unit-assertj`, `instancio-junit`.

Паттерн интеграционного теста (Spring Boot 4):

```java
package hexlet.code.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void testIndex() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk());
    }
}
```

Правила:
- Профиль `test`, отдельная БД in-memory.
- Для авторизованных запросов — JWT в `Authorization: Bearer ...` или `@WithMockUser`/`SecurityMockMvcRequestPostProcessors`.
- Очищай таблицы в `@BeforeEach` с учётом FK (сначала зависимые).
- AssertJ + JsonUnit для JSON, Instancio для генерации тестовых сущностей.
- В Spring Boot 4 `ObjectMapper` для Jackson 3 — `tools.jackson.databind.ObjectMapper`; аннотации остаются `com.fasterxml.jackson.annotation.*`.
- Тесты страниц JTE — см. `references/jte-templates.md`.
- Тесты клади зеркально `app/src/test/java/hexlet/code/app/...`.

## 13. Чего не копировать слепо из java-project-99

- `csrf.disable()` — только для stateless REST. Для JTE-сессий CSRF обязателен.
- `permitAll()` на `/h2-console/**` и Swagger — только dev.
- `debug: true` в `application-prod.yml` — ошибка/риск, не повторять.
- Дефолтный админ с паролем в `DataGenerator` — только dev.
- `JWT sub = email` — лучше `user.id`, чтобы смена email не ломала токены.
- `ddl-auto: update` в prod — временно; по возможности `validate` + миграции.
- Sentry/Sonar/Checkstyle/Spotless — только если согласовано в Plan.
