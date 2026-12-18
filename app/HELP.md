# [ENG] Getting Started

### Reference Documentation

For further reference, please consider the following sections:

* [Official Gradle documentation](https://docs.gradle.org)
* [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/4.1.3/gradle-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.1.3/gradle-plugin/packaging-oci-image.html)
* [jte](https://jte.gg/)
* [Spring Web MVC](https://docs.spring.io/spring-boot/4.1.3/reference/web/servlet.html)
* [Validation](https://docs.spring.io/spring-boot/4.1.3/reference/io/validation.html)
* [Spring Data JPA](https://docs.spring.io/spring-boot/4.1.3/reference/data/sql.html)
* [Spring Security](https://docs.spring.io/spring-boot/4.1.3/reference/web/spring-security.html)
* [H2 Database](https://h2database.com/html/main.html)
* [OpenAPI Generator Gradle plugin](https://github.com/OpenAPITools/openapi-generator/tree/master/modules/openapi-generator-gradle-plugin)
* [OpenAPI Generator Java client](https://openapi-generator.tech/docs/generators/java/)
* [TypeSpec](https://typespec.io/docs/)
* [Tailwind CSS CLI](https://tailwindcss.com/docs/installation/tailwind-cli)
* [Playwright](https://playwright.dev/)
* [Lombok](https://projectlombok.org/)
* [mise](https://mise.jdx.dev/)
* [Spotless](https://github.com/diffplug/spotless)
* [JaCoCo](https://www.jacoco.org/jacoco/)
* [GNU Make](https://www.gnu.org/software/make/manual/make.html)
* [release-please](https://github.com/googleapis/release-please)

### Additional Links

These additional references should also help you:

* [Gradle Build Scans – insights for your project's build](https://scans.gradle.com#gradle)

## jte

This project uses [jte precompiled templates](https://jte.gg/pre-compiling/) by default.
`application.yaml` sets `gg.jte.development-mode=false` and `gg.jte.use-precompiled-templates=true`, so the packaged jar and `bootRun` serve precompiled templates.

For template hot-reload during local development, set `gg.jte.development-mode=true` in an `application-dev.yaml` profile and run with `SPRING_PROFILES_ACTIVE=dev`. For more details, see [the official documentation](https://jte.gg/spring-boot-starter-4/).

---

# [RU]

## Контракт, SDK и сборка

Контракт API описан на TypeSpec в `app/contracts/main.tsp`, сгенерированная спецификация OpenAPI 3.0 лежит в `app/contracts/openapi/openapi.yaml`, Java SDK — в `app/sdk/java` (пакет `hexlet.code.app.sdk`).

```bash
cd app
npm install
npm run api:generate        # TypeSpec -> contracts/openapi/openapi.yaml
./gradlew openApiGenerate   # OpenAPI -> sdk/java
npm run build:css           # Tailwind -> src/main/resources/static/css/main.css
./gradlew test
./gradlew bootRun
```

После изменения контракта запускайте генерацию OpenAPI и SDK, после изменения JTE-шаблонов — сборку CSS.

Проверка воспроизводимости контрактной цепочки:

```bash
make contract-check   # или mise run contract-check
```

Цель устанавливает npm-зависимости (`npm ci`), перегенерирует OpenAPI из TypeSpec (`npm run api:generate`) и Java SDK из OpenAPI (`./gradlew openApiGenerate --rerun-tasks`) и завершается ошибкой, если отслеживаемые файлы в `app/contracts/openapi` или `app/sdk/java` отличаются от закоммиченных или появляются неотслеживаемые сгенерированные файлы. Проверка контракта входит в `make check` и выполняется до тестов, поэтому SDK-интеграционный тест (`BookingSdkIntegrationTest`) в составе `make check` всегда использует актуальный SDK; отдельная цель `make test` запускает только Gradle-тесты без перегенерации контракта.

## Инструменты и проверки

Версии Java и Node закреплены в `mise.toml`:

```bash
mise install
```

Все проверки одной командой:

```bash
mise run check   # или make check
```

Команда собирает jar, проверяет контрактную цепочку (`contract-check`: перегенерация OpenAPI и Java SDK без расхождений в отслеживаемых файлах), запускает Spotless, тесты (включая API-тесты, SDK-интеграционный и дымовой HTTP-тест), JaCoCo, собирает Tailwind CSS и запускает браузерный сценарий Playwright.

Цели Makefile из корня проекта:

```bash
make setup          # сборка jar
make run            # запуск приложения (с предварительной сборкой CSS)
make test           # только Gradle-тесты (без contract-check и браузерного сценария)
make build-css      # сборка Tailwind CSS
make contract-check # проверка воспроизводимости TypeSpec → OpenAPI → Java SDK
make check          # все проверки: контракт, сборка, Spotless, тесты (API, SDK, smoke), JaCoCo, CSS и браузерный сценарий Playwright
```

Форматирование, тесты и покрытие вручную:

```bash
cd app
./gradlew spotlessApply
./gradlew spotlessCheck test jacocoTestReport jacocoTestCoverageVerification
```

Spotless не форматирует сгенерированный SDK (`app/sdk/java`). Порог JaCoCo — 80% строк (LINE) по коду приложения; HTML-отчёт находится в `app/build/reports/jacoco/test/html/`, XML — в `app/build/reports/jacoco/test/jacocoTestReport.xml`.

## Данные и конфигурация

* Приложение использует H2 в файловом режиме: по умолчанию `./data/calendar` относительно каталога `app`. Чтобы сбросить данные, остановите приложение и удалите файл базы в `app/data/`.
* Параметры подключения можно переопределить переменными окружения `APP_DATASOURCE_URL`, `APP_DATASOURCE_USERNAME`, `APP_DATASOURCE_PASSWORD`.
* Правила расписания (часовой пояс, рабочие дни и часы, шаг слотов, окно записи, допустимые длительности) задаются в `app/src/main/resources/application.yaml` в секции `app.schedule`.
* Авторизации нет по условиям прототипа: владелец предопределён, страница `/owner` общедоступна. Для браузерных POST-форм включена CSRF-защита; `/api/**` игнорирует CSRF, так как не использует cookie-аутентификацию.
* Конкурентная запись защищена блокировкой и транзакцией в рамках одного экземпляра приложения.

## Браузерный сценарий

Сценарий на Playwright (`app/src/test/e2e/booking.spec.mjs`) проверяет основной путь бронирования в Chromium: кабинет владельца → создание типа события → каталог типов событий → выбор даты и свободного слота → форма гостя → подтверждение бронирования.

Установка браузера (один раз после `npm ci`):

```bash
cd app
npm ci
npx playwright install chromium
# для Linux/CI с системными зависимостями:
npx playwright install --with-deps chromium
```

Запуск:

```bash
cd app
npm run test:browser   # или make test-browser из корня проекта
```

`npm run test:browser` собирает jar, если его ещё нет, запускает приложение на отдельном порту `18080` с изолированной in-memory H2 БД (`ddl-auto=create-drop`), ждёт готовности и после завершения теста останавливает процесс приложения. Для вывода логов приложения задайте `BROWSER_TEST_VERBOSE=1`, для другого порта — `BROWSER_TEST_PORT`.

Общая команда `mise run check` / `make check` включает этот сценарий после тестов и сборки CSS. В GitHub Actions Chromium устанавливается шагом `Install Playwright Chromium`.

## Релизы (release-please)

Релизы автоматизированы через [release-please](https://github.com/googleapis/release-please) по Conventional Commits.

* Workflow: `.github/workflows/release-please.yml`, триггер — push в `main`. Действие `googleapis/release-please-action` закреплено на полном SHA (`551209b7dd10cb61b2fbcdce28aa097d1e689759`, v5.0.3). Права workflow ограничены `contents: write`, `issues: write` и `pull-requests: write`; используется встроенный `GITHUB_TOKEN`, дополнительных секретов не требуется.
* Конфигурация: `release-please-config.json` в корне репозитория. Стратегия `java` с `skip-snapshot: true` (без отдельных PR для SNAPSHOT-версий), теги без имени компонента (`vX.Y.Z`), `bump-minor-pre-major: true`. Версия проекта обновляется в `app/build.gradle.kts` через `extra-files` (`generic`) по аннотации `// x-release-please-version`.
* Manifest: `.release-please-manifest.json` в корне репозитория, начальная версия — `0.0.1` (соответствует версии проекта).
* Как работает: после мержа изменений в `main` workflow создаёт или обновляет release PR с новой версией, `CHANGELOG.md` и обновлённой версией в `app/build.gradle.kts`. Мерж release PR создаёт git-тег и GitHub Release.
* Команды: отдельных локальных команд для запуска релиза нет — релиз инициируется push в `main`; при необходимости можно запустить workflow вручную через GitHub CLI:
  ```bash
  gh workflow run release-please.yml
  ```
* Требование репозитория: в Settings → Actions → General должно быть разрешено создание pull request'ов GitHub Actions («Allow GitHub Actions to create and approve pull requests»). PR и релизы, созданные через `GITHUB_TOKEN`, не запускают другие workflow; для автоматического прогона CI на release PR потребуется отдельный PAT (не входит в базовую настройку).
* Ярлык `x-release-please-version` в `app/build.gradle.kts` нужно сохранять при изменении версии; `app/Makefile` находит собранный jar по маске `build/libs/app-*.jar`, поэтому смена версии не ломает `make start-jar`.
