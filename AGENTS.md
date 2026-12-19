# AGENT Instructions, Human write-only

## Стек

- Java Spring Boot с поддержкой JTE + Tailwind
- Проект лежит в папке `app/src/main`
- Код программы: `app/src/main/java`
- JTE-шаблоны: `app/src/main/jte`
- Статика и конфиги: `app/src/main/resources`
- Тесты: `app/src/test` (зеркально `main`)
- Генерируемые пути: `app/contracts/openapi/openapi.yaml`, `app/sdk/java/**`, `app/src/main/resources/static/css/main.css` — не редактировать вручную; генерировать командами (`mise run contract-check`, `make build-css`).
- Документацию по стартерам и Spring Boot брать ссылки с [HELP.md](app/HELP.md), в случае добавления стартера, добавлять, после "---" разрешена документация на русском.
- [README.md](README.md) Human write-only
- Вся папка .opencode Human write-only
- Прямой референс проекта - [Cal.com](https://cal.com/)
- До стабилизации команд они хранятся в [HELP.md](app/HELP.md)

## Как мы работаем

1) Я даю тебе задачу в режиме `Plan`. В этот момент доступен поиск решений в [HELP.md](app/HELP.md) и переход в интернет по ссылкам оттуда
2) Обсуждаем возможные решения задачи и выбираем лучшие в нашем стеке
3) <a id="this-point"> </a>Я тебя запускаю в режиме `Build`. В этот момент ты начинаешь писать решение задачи в ветке `AiWorking`. После завершения делаешь Pull Request в `main`
4) Происходит ручная проверка мной и автоматическая тобой в режиме `step-review`

После оценки возможен возврат к пункту 1, если отклонён PR.

Краткая выжимка каждого этапа записана в [STEPS.md](STEPS.md) и заполняется в конце этапа [3](#this-point) — по завершении Build, перед созданием PR.

## Правила коммитов

- Коммиты должны быть структурированы логически: не надо запихивать весь код в один коммит.
- Должны теперь соответствовать конвенции https://www.conventionalcommits.org/en/v1.0.0/
- Коммит реализации ссылается на закрываемый тикет: `feat: ... (#123)`.

## Команды

### Версии Java и Node закреплены в `mise.toml`:

```bash
mise install
```

### Все проверки одной командой:

```bash
mise run check   # или make check
```

Команда собирает jar, проверяет контрактную цепочку (`contract-check`: перегенерация OpenAPI и Java SDK без расхождений в отслеживаемых файлах), запускает Spotless, тесты (включая API-тесты, SDK-интеграционный и дымовой HTTP-тест), JaCoCo, собирает Tailwind CSS и запускает браузерный сценарий Playwright.

### Цели Makefile из корня проекта:

```bash
make setup          # сборка jar
make run            # запуск приложения (с предварительной сборкой CSS)
make test           # только Gradle-тесты (без contract-check и браузерного сценария)
make build-css      # сборка Tailwind CSS
make contract-check # проверка воспроизводимости TypeSpec → OpenAPI → Java SDK
make check          # все проверки: контракт, сборка, Spotless, тесты (API, SDK, smoke), JaCoCo, CSS и браузерный сценарий Playwright
```

### Форматирование, тесты и покрытие вручную:

```bash
cd app
./gradlew spotlessApply
./gradlew spotlessCheck test jacocoTestReport jacocoTestCoverageVerification
```

Spotless не форматирует сгенерированный SDK (`app/sdk/java`). Порог JaCoCo — 80% строк (LINE) по коду приложения; HTML-отчёт находится в `app/build/reports/jacoco/test/html/`, XML — в `app/build/reports/jacoco/test/jacocoTestReport.xml`.

## Agent skills

### Issue tracker

Issues and specs live in GitHub Issues of `NeoEmo/ai-for-developers-project-386`; use the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Default canonical labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: glossary `GLOSSARY.md` at the repo root and decisions in `docs/adr/`. See `docs/agents/domain.md`.

### Optional skills

Additional `mattpocock/skills` are not installed by default. Review the catalog in `docs/agents/optional-skills.md` and agree during Plan before installing one.