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
- `mise run check` / `make check` — единая команда: сборка jar, Spotless, 39 тестов (включая HTTP smoke), JaCoCo (LINE ~94.9%, порог 80%) и сборка CSS;
- `./gradlew spotlessCheck test jacocoTestReport jacocoTestCoverageVerification --rerun-tasks` — 38 тестов, 0 падений;
- workflow `Tests.yml` и `Makefile.yml` вызывают единую команду проверок, `jdx/mise-action` закреплён на полном SHA;
- приложение запущено и страницы проверены визуально по скриншотам.

## Шаг 4. Первая фича: главная страница

**Статус:** выполнен

**Что сделано:**
- установлены community-скиллы `grill-with-docs`, `grilling`, `domain-modeling`, `implement`, `tdd`, `code-review`; обновлены `skills-lock.json` и `docs/agents/optional-skills.md`;
- главная страница `/` открывается и ведёт на страницу выбора типа встречи `/event-types`; бронирование реализовано полностью (не заглушка), так как кодовая база опередила шаг;
- проведено интервью `grill-with-docs`: решение по CTA «Записаться →» (градиент `orange-500 → red-500` через `::before`, подъём/scale, сдвиг стрелки, `prefers-reduced-motion`) и по логотипу в шапке (3D-поворот иконки `rotateY(-25deg)`, сдвиг и цвет текста на `orange-600`, focus-ring, `prefers-reduced-motion`); анимации работают на всех страницах, CSS-only;
- `make run` / `mise run run` теперь сначала вызывает существующий `build-css`, затем `gradlew bootRun`; обновлён `app/HELP.md`;
- создан `GLOSSARY.md` (единый английский словарь: `Owner`, `Guest`, `EventType`, `Slot`, `Booking`, `Conflict`, `Availability`, `Schedule`, `Booking window`, `Main page`);
- созданы 6 ADR в `docs/adr/eng/` и `docs/adr/rus/` (единая нумерация и имена файлов); ADR `0001` и `0002` помечены как кандидаты на рефакторинг, в `docs/agents/domain.md` отражена двуязычная структура;
- добавлены `docs/agents/precedence.md` (иерархия Проект/ТЗ → Community → наши скиллы и агенты, правило конфликтов и внешний контракт установленных скиллов), ссылка на него в `docs/agents/optional-skills.md`;
- наши `.opencode`-скиллы и `step-review` согласованы с установленными community-скиллами; права `step-review` дополнены для запуска `code-review` и необходимых read-only git-команд;
- `code-review` (Standards и Spec) проведён, замечания исправлены; `code-review`/`cve-research` и порядок приоритетов зафиксированы в документации.

**Проверка:**
- `mise run check` / `make check` — зелёный: 39 тестов (включая `PageControllerTest` для главной страницы и `AppSmokeTest`), Spotless, JaCoCo (LINE ~94.9%, порог 80%), сборка jar и CSS;
- GitHub Actions по PR #5 — все проверки success (включая `Build and analyze`, `Start build`, `SonarCloud Code Analysis`);
- `make run` проверен реальным запуском: `npm ci` → `npm run build:css` → `gradlew bootRun`;
- визуальная проверка CTA и логотипа в браузере: покой, `hover`, клавиатурный `focus-visible`, `prefers-reduced-motion`.

**Примечание:** работа шла с опережением (главная и бронирование появились ещё на шаге 2), а PR #5 на момент записи требует обновления заголовка/описания перед мержем.

## Шаг 5. Спецификация, тикеты и автоматизированный цикл проверок

**Статус:** выполнен

**Что сделано:**
- установлены и зафиксированы community-скиллы `wayfinder`, `to-spec`, `to-tickets`; обновлены `skills-lock.json` и `docs/agents/optional-skills.md`;
- проведён `wayfinder` по ТЗ «Что должно уметь приложение» и зафиксированы решения: системный `id` EventType, обязательные `guestName`/`guestEmail`, английские канонические термины + русские UI-переводы, текущие правила расписания, критерий предстоящих `startAt >= now`;
- через `to-spec` опубликована спецификация #6, через `to-tickets` создан граф тикетов #7–#12: контрактная цепочка #7 — предшественник API-тестов #10; терминология #8 — первая функция, от неё зависят браузерный сценарий #11 и release-please #12; негативная проверка #9 независима;
- #7: в `app/Makefile` добавлены `npm-deps` и `contract-check` (TypeSpec → OpenAPI → Java SDK, проверка diff и untracked-файлов), `check` выполняет `setup contract-check build-css`, затем тесты; обновлены корневой `Makefile`, `mise.toml`, `app/HELP.md`;
- #8: в `GLOSSARY.md` добавлены русские UI-переводы в скобках; JTE-страницы, flash/error-сообщения и тесты переведены на «тип события», «бронирование/забронировать», «предстоящие бронирования», «Кабинет владельца календаря»; маршруты, API-контракт, CSS и поведение сохранены;
- #10: `BookingApiTest` и `BookingSdkIntegrationTest` дополнены сценариями пересечения Booking разных EventType (`409` с понятным сообщением), бронирования встык, списка предстоящих Booking разных типов с порядком и границей `startAt >= now`;
- #11: добавлен Playwright-сценарий `app/src/test/e2e/booking.spec.mjs` (кабинет владельца → создание типа события → каталог → календарь → слот → форма гостя → успех) и раннер `app/scripts/run-browser-tests.mjs` с изолированной in-memory H2 на порту 18080 и очисткой процесса; `@playwright/test` 1.66.1 закреплён, `test-browser` включён в `check`, CI устанавливает Chromium; обновлены `app/HELP.md` и `.gitignore`;
- #9: выполнена негативная проверка — при временном отключении проверки пересечений в `BookingService` тест `BookingServiceTest.rejectsOverlappingSlotsOfDifferentEventTypes` падает с `AssertionError`, после отката проходит; команда и вывод зафиксированы в комментариях #9;
- #12: настроен release-please — workflow на `push` в `main` (+ `workflow_dispatch`), действие `googleapis/release-please-action` закреплено на SHA v5.0.3 `551209b7dd10cb61b2fbcdce28aa097d1e689759`, права `contents: write`, `issues: write`, `pull-requests: write`, конфигурация `java` со `skip-snapshot` и `extra-files` для `app/build.gradle.kts`, manifest `0.0.1`; `app/Makefile` ищет jar по маске версии; документация в `app/HELP.md`;
- проведён `code-review` (Standards + Spec); замечания исправлены коммитом `c9d9f59`: добавлен `issues: write` для release-please, актуализирован пример в `docs/agents/precedence.md`, добавлены `npm-deps` в `.PHONY` и проверка untracked-файлов в `contract-check`, браузерный тест перенесён в `app/src/test/e2e`, синхронизирован `app/HELP.md`, перегенерирован `main.css`; worktrees тикетов очищены;
- изменения human write-only файлов (`AGENTS.md`, `.opencode`) в коммитах — правки пользователя, закоммиченные по его прямому разрешению.

**Проверка:**
- `mise run check` / `make check` — зелёный: contract-check (TypeSpec → OpenAPI → SDK без расхождений), сборка jar, Spotless, 40 тестов (API, страницы, SDK-интеграция, smoke, сервисы), JaCoCo LINE ≥ 80% (~94.9%), сборка Tailwind CSS, Playwright-сценарий в Chromium (`1 passed`);
- негативная проверка #9: падение одного теста при нарушении правила бронирования подтверждено, откат и повторный зелёный прогон подтверждены;
- рабочие деревья тикетов удалены, интеграционная ветка `AiWorking` готова к PR в `main`.

## Шаг 6. Реализация

**Статус:** выполнен

**Что сделано:**
- спецификация #6 и граф тикетов #7–#12 реализованы через `/implement-spec` в интеграционной ветке `AiWorking` с отдельными worktree для исполнителей и общим ревью; PR #13 смержен в `main`;
- #7: TypeSpec → OpenAPI → Java SDK проверяются в общей команде (`contract-check`), включая новые файлы; #8: синхронизированы `GLOSSARY.md` и русские UI-подписи; #10: API/SDK-тесты покрывают пересечения разных EventType, бронирование встык и предстоящие Booking; #11: Playwright-сценарий бронирования запускается в общем `check` и CI; #9: негативная проверка падения теста при временном нарушении правила пересечений; #12: release-please настроен и создал release PR #21 (релиз `0.1.0`, тег `v0.1.0`);
- ретроспективно оформлены wayfinder-карта #14, закрытые решения #15–#19 и первый вертикальный тикет #20 (список типов встреч через полную контрактную цепочку);
- проведены `code-review` (Standards/Spec) и `cve-research`; замечания исправлены в `c9d9f59`, SonarCloud-замечания — в `185533f`;
- соответствие коммитов и тикетов: #7 — `e4e3cf6` (merge `e839653`); #8 — `dc86bb7`, `dbda028`; #10 — `c977f0f`, `e65295a`; #11 — `f33e7d3`, `04e98e6`, `437ed0d` (merge `deb14b4`); #12 — `c8a6c3c`, `e880d34`, `1306466`; #9 и #20 — доказательства в комментариях к тикетам; служебные исправления — `c9d9f59`, `185533f`, `dea3c36`.

**Проверка:**
- `mise run check` / `make check` — зелёный: contract-check, сборка jar, Spotless, 40 тестов (API, SDK, страницы, сервисы, smoke), JaCoCo LINE ≥ 80% (~94.9%), Tailwind CSS, Playwright Chromium (`1 passed`);
- GitHub Actions по PR #13 — все проверки success, включая `SonarCloud Code Analysis`;
- release-please workflow успешно создал PR #21; после мержа образован релиз `0.1.0` и тег `v0.1.0`.

## Шаг 7. Тесты списка Booking у Owner и пересечения Booking 60+30 минут

**Статус:** выполнен

**Что сделано:**
- по спецификации #25 и тикетам #23 и #24 добавлены две независимые проверки без изменения production-кода;
- #23: отдельный Playwright-сценарий `app/src/test/e2e/owner-bookings.spec.mjs`, в котором Owner создаёт EventType, Guest бронирует Slot, а затем Owner видит Booking в секции «Предстоящие бронирования» с названием EventType, именем и email Guest, датой и временем Slot; данные уникальны для изоляции теста;
- #24: сервисный тест `BookingServiceTest.rejectsPartiallyOverlappingBookingOfDifferentDuration` — после Booking 60-минутного EventType в 10:00 по Москве попытка Booking 30-минутного EventType в 10:30 отклоняется с `SlotUnavailableException`, в репозитории остаётся одна Booking;
- исправлены замечания code-review: общие шаги браузерного сценария вынесены в helper-модуль `app/src/test/e2e/booking-flow.mjs`, оба spec-файла используют его; переменные переименованы по глоссарию (`eventTypeTitle`/`eventTypeDescription`), хардкод `http://localhost` заменён вычислением относительно `page.url()`, в `BookingServiceTest` вынесен приватный helper проверки отказа `SlotUnavailableException`;
- в `STEPS.md` добавлен раздел о выполненных проверках.

**Проверка:**
- `mise run check` — зелёный: contract-check (TypeSpec → OpenAPI → SDK без расхождений), сборка jar, Spotless, Gradle-тесты (включая `BookingServiceTest`), JaCoCo LINE ≥ 80%, сборка Tailwind CSS, Playwright Chromium (`2 passed`).

## Шаг 8. Docker и деплой на Render

**Статус:** выполнен

**Что сделано:**
- добавлен корневой `Dockerfile` (multi-stage `eclipse-temurin:25-jdk` → `eclipse-temurin:25-jre`, non-root `appuser`, сборка `bootJar`, `ENTRYPOINT java -jar`), `.dockerignore`;
- приложение слушает порт из `PORT` (`server.port: ${PORT:8080}`), браузерный раннер переведён на `PORT`; в контейнере H2 in-memory (`jdbc:h2:mem:calendar;DB_CLOSE_DELAY=-1`) — внешняя БД и диск не нужны, данные сбрасываются при перезапуске/редеплое;
- добавлен `app/scripts/docker-check.mjs`: собирает образ, запускает контейнер с `PORT`, проверяет HTTP `/` и `/api/event-types`, очищает контейнер; цель `docker-check` включена в `mise run check` / `make check` и CI;
- добавлен безопасный шаблон `opencode.json.example` для Render MCP (`https://mcp.render.com/mcp`, `RENDER_API_KEY` только из env), `.env*` и `opencode.json` в `.gitignore`; реальные ключи/сессии в репозиторий не попадают;
- через Render MCP создан сервис `calendar-booking-386` (`srv-dcjco9gu01pc73c18bag`) из ветки `AiWorking`, Docker runtime, free plan, region Frankfurt; деплой `dep-dcjcoa8u01pc73c18dkg` — `live`, публичный URL: https://calendar-booking-386.onrender.com;
- на публичном URL проверены: `GET /` (`200 Calendar`), Playwright-сценарии бронирования и отображения у владельца (2 passed), API-запись, список предстоящих и отказ `409` с сообщением `Это время уже занято. Выберите другое время.`;
- в `README.md` оставлена только ссылка на публичный URL приложения; подробные разделы README убраны по решению пользователя (безопасный шаблон MCP остаётся в `opencode.json.example`).

**Проверка:**
- `mise run check` — зелёный: contract-check, сборка jar, Spotless, 40 тестов, JaCoCo, CSS, 2 Playwright-теста, `docker-check` (образ собран, контейнер поднялся по `PORT` и ответил на HTTP-проверки);
- Render deploy `live`; публичный URL отвечает `200`, браузерные сценарии на нём проходят, конфликт бронирования отклоняется с `409`.
