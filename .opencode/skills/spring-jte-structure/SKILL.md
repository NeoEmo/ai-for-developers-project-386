---
name: spring-jte-structure
description: "Справочник и планировщик структуры проекта и фич на Spring Boot + JTE: пакеты, сущности, DTO, MapStruct-мапперы, сервисы, репозитории, REST- и веб-контроллеры, JTE-шаблоны, Tailwind, конфиги и тесты. Использовать Plan-агенту для проектирования структуры, а Build-агенту — как дополнение к установленным implement/implement-spec, tdd и domain-modeling."
version: 0.1.1
last_changelog: "исправлены конфликты со скиллами setup-matt-pocock-skills"
---

# Структура Spring Boot + JTE

Скилл для Plan- и Build-агентов: как проектировать и создавать структуру приложения в этом проекте, опираясь на проверенные паттерны из референсов.

- Backend-паттерны: `references/spring-boot.md`
- JTE-шаблоны и фронтенд: `references/jte-templates.md`

## Когда применять
- Plan проектирует новую фичу, сущность, экран или каркас проекта.
- Build создаёт пакеты, классы, шаблоны, конфиги и тесты по плану.
- Нужно добавить зависимость/стартер и правильно разложить код по слоям.
- Нужно понять, куда положить файл и как назвать класс/шаблон в этом проекте.

Не применять:
- для ревью готового PR и CVE — это установленный `code-review` и `step-review` / `cve-research`;
- для изменения `.opencode`, `README.md`, `AGENTS.md` — они Human write-only.

## Приоритет и совместимость с установленными скиллами
- Установленные скиллы из `.agents/skills` имеют приоритет. При конфликте следуй им, а этот скилл используй как справочник по Spring/JTE-структуре и именованию.
- **Plan:**
  - `grill-with-docs`, `grilling`, `domain-modeling` — для интервью, терминов, `GLOSSARY.md` и ADR. Сначала читай `GLOSSARY.md`, `docs/adr/**`, `docs/agents/domain.md`; не дублируй и не переписывай доменные документы.
  - `spring-jte-structure` только предлагает техническую структуру, пути и классы.
- **Build:**
  - основной процесс — `implement` / `implement-spec`; тесты — `tdd` на согласованных seams; ревью — `code-review`. Этот скилл не заменяет их и не создаёт код в обход TDD.
  - применяй карту слоёв и соглашения именования внутри процесса `implement` / `implement-spec`.
- Не вызывай `code-review` и `step-review` из этого скилла и не меняй `GLOSSARY.md`, `docs/adr/**`, `docs/agents/**`, `.opencode`, `README.md`, `AGENTS.md`.

## Правила проекта (AGENTS.md)
- Стек: Java 25, Spring Boot 4.x (сейчас 4.1.3), Gradle Kotlin DSL, JTE 3.2.5 (`jte-spring-boot-starter-4`) + Tailwind.
- Код: `app/src/main/java` (базовый пакет `hexlet.code.app`).
- JTE-шаблоны: `app/src/main/jte` (не `resources/templates`).
- Статика и конфиги: `app/src/main/resources`.
- Тесты: `app/src/test/java` — зеркально структуре `main`.
- При добавлении стартера/зависимости обновить `app/HELP.md` (ссылки на документацию; русский текст — только после `---`).
- Не менять `.opencode`, `README.md`, `AGENTS.md`.
- Ориентир продукта — Cal.com; решения не должны противоречить согласованному в Plan стеку.

## Карта структуры

```text
app/
├─ build.gradle.kts
├─ src/main/java/hexlet/code/app/
│  ├─ AppApplication.java
│  ├─ model/              # JPA-сущности, BaseEntity, ExtendedEqualsAndHashCode
│  ├─ repository/         # Spring Data JPA + JpaSpecificationExecutor
│  ├─ dto/
│  │  ├─ BasePage.java    # page-DTO для JTE (flash, flashType)
│  │  └─ <entity>/        # EntityDTO, EntityCreateDTO, EntityPatchDTO, EntityParamsDTO
│  ├─ mapper/             # MapStruct, ReferenceMapper, JsonNullableMapper
│  ├─ service/            # CRUDService + реализации, @Service @Transactional
│  ├─ api/controller/     # @RestController для REST API (/api/...)
│  ├─ controller/         # @Controller для JTE-страниц (возвращают имя шаблона)
│  ├─ exception/          # доменные RuntimeException
│  ├─ handler/            # @RestControllerAdvice / @ControllerAdvice
│  ├─ config/             # SecurityConfig, EncodersConfig, initializer'ы
│  ├─ specification/      # JPA Criteria Specification для фильтров
│  ├─ component/          # @ConfigurationProperties и вспомогательные бины
│  └─ utils/              # JWTUtils, UserUtils, NamedRoutes
├─ src/main/jte/
│  ├─ layout/page.jte     # общий layout
│  ├─ index.jte           # главная
│  └─ <feature>/          # showAll.jte, show.jte, ...
├─ src/main/resources/
│  ├─ application.yaml
│  ├─ application-dev.yaml / application-prod.yaml / application-test.yaml
│  └─ static/css/main.css # собирается Tailwind
└─ src/test/java/hexlet/code/app/  # тесты зеркально main
```

## Соглашения именования
| Что | Имя | Где |
|---|---|---|
| Сущность | `Task`, `Book`, `User` | `model` |
| Базовый класс сущности | `BaseEntity`, `ExtendedEqualsAndHashCode` | `model` |
| Репозиторий | `TaskRepository` | `repository` |
| Полный DTO | `TaskDTO` | `dto/task` |
| Создание | `TaskCreateDTO` | `dto/task` |
| Частичное обновление | `TaskPatchDTO` (с `JsonNullable`) | `dto/task` |
| Фильтры списка | `TaskParamsDTO` | `dto/task` |
| Маппер | `TaskMapper` | `mapper` |
| Сервис | `TaskService implements CRUDService<...>` | `service` |
| REST-контроллер | `TaskController` | `api/controller` |
| Веб-контроллер (JTE) | `TaskPageController` | `controller` |
| Исключение | `ResourceNotFoundException` | `exception` |
| Обработчик ошибок | `GlobalExceptionsHandler` | `handler` |
| Спецификация | `TaskSpecification` | `specification` |
| Page-DTO | `UrlsPage extends BasePage` | `dto` |
| Шаблон страницы | `urls/showAll.jte` | `src/main/jte` |
| Layout | `layout/page.jte` | `src/main/jte/layout` |

## Режим Plan: спроектировать структуру
Не пиши код и не меняй файлы. Сначала выясни недостающее. Затем выдай план:

1. **Цель фичи и критерии приёмки** — 3–7 проверяемых пунктов.
2. **Изменения в build-конфиге** — какие стартеры/зависимости добавить и зачем; какие ссылки добавить в `app/HELP.md`.
3. **Модель данных** — сущности, поля, связи, ограничения, миграции/обновление схемы.
4. **Структура файлов** — таблица: путь, класс/шаблон, ответственность, действие (`создать` / `изменить`).
5. **REST API и/или веб-маршруты** — методы, пути, статусы, формы, редиректы.
6. **Шаблоны и статика** — layout, страницы, page-DTO, CSS/Tailwind.
7. **Тесты** — какие сценарии покрыть и где будут файлы (зеркально `main`).
8. **Безопасность и ограничения** — авторизация, валидация, CSRF, секреты, риски.
9. **Порядок реализации** для Build.

Можно использовать сокращённый формат:
```text
Создать:
- app/src/main/java/.../model/Book.java — сущность
- app/src/main/java/.../dto/book/BookDTO.java — DTO
...
Изменить:
- app/build.gradle.kts — добавить spring-boot-starter-data-jpa
- app/HELP.md — добавить ссылки
Проверить:
- ...
```

## Режим Build: создать структуру
Выполняй работу в рамках установленного процесса: `implement` / `implement-spec` → `tdd` (тесты на согласованных seams) → `code-review`. Этот раздел задаёт только Spring/JTE-структуру и артефакты, а не отменяет TDD и ревью.

1. Прочитай план из Plan и текущее состояние файлов (не перезаписывай существующее без проверки).
2. Обнови `app/build.gradle.kts` (и `app/HELP.md` при новом стартере).
3. Создавай слои по порядку:
   `model` → `repository` → `dto` → `mapper` → `service` → `exception`/`handler` → `api/controller` и/или `controller` → `config` → `resources/application*.yaml` → JTE-шаблоны → CSS → тесты.
4. Придерживайся паттернов из `references/spring-boot.md` и `references/jte-templates.md`, но адаптируй под текущий проект и план.
5. Для JTE-страниц используй `@Controller`, возвращай имя шаблона и клади page-DTO в модель под именем `page`.
6. Для REST API используй `@RestController` в `api/controller` с префиксом `/api`.
7. Тесты пиши по `tdd`: сначала тест на согласованном seam, затем минимальная реализация. Если `tdd`/`implement` недоступны в текущем режиме — следуй тому, что разрешено, и явно укажи ограничение.
8. После изменений проверь компиляцию/тесты, если это разрешено в текущем режиме; сообщи, что не проверено.

## Чек-лист готовности
- [ ] Файлы лежат в правильных каталогах и пакетах `hexlet.code.app.*`.
- [ ] Нет изменений в `.opencode`, `README.md`, `AGENTS.md`.
- [ ] При добавлении стартера обновлён `app/HELP.md`.
- [ ] Сущности, DTO, мапперы, сервисы и контроллеры названы по соглашениям.
- [ ] REST- и веб-контроллеры не перепутаны (`@RestController` vs `@Controller`).
- [ ] JTE-шаблоны лежат в `app/src/main/jte`, layout переиспользуется.
- [ ] Пользовательский ввод валидируется; вывод экранируется; CSRF учтён для форм.
- [ ] Секреты не захардкожены; пароли/ключи из env или `.secrets`.
- [ ] Тесты добавлены по `tdd`, зеркально `main`, и покрывают ключевые сценарии.
- [ ] Не изменены `GLOSSARY.md`, `docs/adr/**`, `docs/agents/**` и Human write-only файлы.
- [ ] В отчёте перечислено, что создано/изменено и что осталось проверить.

## Чего не копировать слепо из референсов
- Из `java-project-99`: `csrf.disable()` — только для stateless REST с JWT; для JTE с сессиями CSRF оставляем. H2-консоль, `debug: true`, дефолтный админ и пароль — только dev/test, не prod. `JWT sub` лучше делать по id, а не по email.
- Из `java-project-72`: это Javalin, а не Spring Boot. Не тащить `io.javalin.*`, `JavalinTest`, ручные JDBC-репозитории и `ctx.render(...)`; брать только идеи page-DTO, layout, flash, NamedRoutes, Tailwind и тестов HTML, адаптируя под Spring MVC + JTE.
