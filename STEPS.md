# Этапы проекта

## Шаг 1. Ознакомление с .md файлами и референсом

**Статус:** выполнен

**Что сделано:**
- прочитаны `AGENTS.md`, `README.md`, `STEPS.md`, `app/HELP.md`, `.github/workflows/README.md`;
- просмотрены `.opencode/agents/step-review.md` и скиллы `cve-research`, `github-issue` (только для контекста, не изменялись);
- изучен референс [Cal.com](https://cal.com/) и ссылки из `app/HELP.md`.

**Результат:**
- стек: Java 25, Spring Boot 4.1.3, JTE (+ Tailwind), Gradle;
- структура: код в `app/src/main/java`, шаблоны в `app/src/main/jte`, ресурсы в `app/src/main/resources`, тесты в `app/src/test` зеркально `main`;
- правила: `README.md`, `AGENTS.md` и `.opencode` — human write-only; при добавлении стартера обновлять `app/HELP.md`;
- процесс: Plan → Build в ветке `AiWorking` → PR в `main` → step-review;
- текущее состояние: есть только `build.gradle.kts` и `application.yaml`, кода, шаблонов и тестов нет;
- референс Cal.com: бронирование по ссылке, типы событий, доступность, буферы и лимиты, отмена/перенос, синхронизация календарей, API.

**Ограничение:** видео «как это должно работать» (`files.hexlet.app/a/2ipc5m`) посмотреть не удалось — требуется текстовая постановка задачи.

## Шаг 2. Написание прототипа

**Статус:** выполнен

**Что сделано:**
- TypeSpec-контракт `app/contracts/main.tsp` (типы встреч, слоты, брони, предстоящие встречи, ошибки) и сгенерированная OpenAPI 3.0 спецификация `app/contracts/openapi/openapi.yaml`;
- из OpenAPI через Gradle-плагин `org.openapi.generator` 7.28.0 генерируется Java SDK (`okhttp-gson`) в `app/sdk/java`; SDK используется в интеграционном тесте против реального HTTP API на случайном порту;
- зависимости Spring Boot: Web MVC, Validation, Data JPA, Security; Lombok для сокращения boilerplate; H2 в файловом режиме (`./data/calendar`), тестовый профиль — in-memory H2; тестовые зависимости сгенерированного SDK — OkHttp 5.5.1;
- JPA-сущности `EventType`, `Booking` с индексом по времени; проверка пересечений полуоткрытых интервалов `[start, end)`, встык разрешён;
- правила расписания вынесены в `app.schedule` (`ScheduleProperties`): `Europe/Moscow`, Пн–Пт 09:00–18:00, шаг 30 минут, окно 14 дней с завтрашнего дня, длительность 30–240 минут кратно 30; используется внедряемый `Clock`;
- `ScheduleService`, `AvailabilityService`, `EventTypeService`, `BookingService`: генерация слотов, фильтрация занятых и частично пересекающихся слотов разных типов, атомарная запись под `ReentrantLock` + `TransactionTemplate` (при одновременных запросах успешна ровно одна бронь, остальные получают `409`);
- REST API `/api/event-types`, `/api/event-types/{id}`, `/api/event-types/{id}/slots`, `/api/event-types/{id}/bookings`, `/api/bookings/upcoming` с JSON-ошибками `400/404/409`;
- JTE-страницы: главная со списком типов, страница типа с календарём на 14 дней, форма записи гостя, кабинет владельца с формой создания типа и списком предстоящих встреч, страница ошибки; Tailwind CSS собран в `static/css/main.css`;
- Spring Security: `permitAll()` для прототипа, CSRF для браузерных POST-форм, `/api/**` без CSRF; ошибки без стектрейсов, H2-консоль отключена;
- тесты (33): юнит-тесты правил расписания, сервисов и конкурентного бронирования, MockMvc-тесты API и JTE-страниц, интеграционный сценарий через сгенерированный Java SDK;
- обновлены `app/HELP.md` (ссылки на документацию и русская инструкция), `README.md` (строка о хранении данных), `.gitignore`.

**Проверка:**
- `./gradlew test` — 33 теста, все успешны;
- `npm run api:generate`, `./gradlew openApiGenerate`, `npm run build:css` — выполняются без ошибок;
- ручная проверка страниц и API через запуск приложения.

## Шаг 3. Полировка v1

**Статус:** выполнен

**Что сделано:**
- Mise установлен глобально, версии Java (`temurin-25.0.1+8.0.LTS`) и Node (`26.15.0`) закреплены в `mise.toml`; оба workflow (`Tests.yml`, `Makefile.yml`) используют `jdx/mise-action@v5` вместо хардкода версий;
- Spotless 8.12.0 настроен на ручной Java-код (`src/main/java`, `src/test/java`), сгенерированный SDK исключён; код отформатирован (`spotlessApply`), `spotlessCheck` добавлен в проверки;
- JaCoCo настроен с `jacocoTestReport` (HTML/XML) и `jacocoTestCoverageVerification` (LINE >= 80%), проверка включена в `check` и CI; `lombok.config` включает `lombok.addLombokGeneratedAnnotation`, сгенерированные JTE-классы исключены из расчёта;
- публичный фронтенд приведён к скриншотам из референса: лендинг `Calendar`, выбор типа встречи `/event-types`, 3-колоночный календарь `/event-types/{id}` (информация, месячная сетка с количеством свободных слотов, статусы слотов), подтверждение `/event-types/{id}/book`, успех `/event-types/{id}/book/success`, «Предстоящие события» `/bookings/upcoming`, кабинет владельца `/owner`;
- добавлены серверные расчёты месячной сетки, статусов слотов дня (`AvailabilityService.getDaySlots`) и получения записи для success-страницы (`BookingService.getById`); русские форматы дат/времени в `TimeFormatter`;
- Makefile стандартизирован (цели `setup`, `start-jar`, `run`, `test`, `build-css`, без win-вариантов), workflow `Makefile.yml` проверяет цели из корня;
- тесты расширены до 38, добавлены `TimeFormatterTest`, `NamedRoutesTest`, сценарии новых страниц/статусов/ошибок;
- обновлены `app/HELP.md` и `STEPS.md`.

**Проверка:**
- `mise install` — Java 25.0.1 Temurin, Node 26.15.0;
- `mise run check` / `make check` — единая команда: сборка jar, Spotless, 38 тестов, JaCoCo (LINE ~94.9%, порог 80%), сборка CSS и smoke-проверка приложения;
- `./gradlew spotlessCheck test jacocoTestReport jacocoTestCoverageVerification --rerun-tasks` — 38 тестов, 0 падений;
- workflow `Tests.yml` и `Makefile.yml` вызывают единую команду проверок, `jdx/mise-action` закреплён на полном SHA;
- приложение запущено и страницы проверены визуально по скриншотам.
