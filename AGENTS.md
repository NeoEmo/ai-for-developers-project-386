# AGENT Instructions, Human write-only

## Стек

- Java Spring Boot с поддержкой JTE + Tailwind
- Проект лежит в папке `app/src/main`
- Код программы: `app/src/main/java`
- JTE-шаблоны: `app/src/main/jte`
- Статика и конфиги: `app/src/main/resources`
- Тесты: `app/src/test` (зеркально `main`)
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

## Agent skills

### Issue tracker

Issues and specs live in GitHub Issues of `NeoEmo/ai-for-developers-project-386`; use the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Default canonical labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: glossary `GLOSSARY.md` at the repo root and decisions in `docs/adr/`. See `docs/agents/domain.md`.

### Optional skills

Additional `mattpocock/skills` are not installed by default. Review the catalog in `docs/agents/optional-skills.md` and agree during Plan before installing one.