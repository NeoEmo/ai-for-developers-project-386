# Календарь звонков

[![hexlet-check](https://github.com/NeoEmo/ai-for-developers-project-386/actions/workflows/hexlet-check.yml/badge.svg)](https://github.com/NeoEmo/ai-for-developers-project-386/actions)

Учебный проект Хекслета: https://ru.hexlet.io/programs/ai-for-developers  
Как это должно работать: https://files.hexlet.app/a/2ipc5m

## Публичная ссылка

Приложение развёрнуто на Render: **https://calendar-booking-386.onrender.com**

Бесплатный инстанс Render засыпает после ~15 минут без запросов; первый запрос после паузы может отвечать заметно дольше.

## Стек

- Java 25, Spring Boot 4.1.3, Gradle Kotlin DSL
- JTE + Tailwind CSS (без JavaScript)
- H2 (файловая локально, in-memory в Docker), Spring Data JPA
- OpenAPI Generator + TypeSpec, JUnit 5, MockMvc, Playwright, Docker

## Установка и запуск

```bash
git clone https://github.com/NeoEmo/ai-for-developers-project-386.git
cd ai-for-developers-project-386
mise install
mise run check   # все проверки, включая браузерный сценарий и Docker smoke
mise run run     # локальный запуск приложения (с предварительной сборкой CSS)
```

Локальный запуск также доступен из `app`: `./gradlew bootRun`. Команды подробно описаны в [AGENTS.md](AGENTS.md) и [app/HELP.md](app/HELP.md).

### Docker

```bash
docker build -t calendar-booking-app .
docker run --rm -e PORT=8080 -p 8080:8080 calendar-booking-app
```

В контейнере приложение слушает порт из переменной окружения `PORT` (по умолчанию 8080) и использует H2 in-memory; внешняя база данных не требуется.

Отдельная проверка образа: `mise run docker-check` (или `make docker-check`) — собирает образ, запускает контейнер с `PORT=18081` и проверяет HTTP-ответы `/` и `/api/event-types`.

## Хранение данных

- **Локальный запуск (не Docker):** H2 в файле `app/data/calendar` (относительно каталога `app`); данные сохраняются между запусками. Для сброса остановите приложение и удалите файл базы в `app/data/`.
- **Docker и Render:** H2 in-memory (`jdbc:h2:mem:calendar;DB_CLOSE_DELAY=-1`); **данные сбрасываются при перезапуске или редеплое контейнера**, постоянный диск не подключён.

## Подключение MCP Render (без секретов)

Render MCP доступен по адресу `https://mcp.render.com/mcp`. В репозитории лежит безопасный шаблон `opencode.json.example` для OpenCode: ключ подставляется только из переменной окружения `RENDER_API_KEY`, реальный `opencode.json` и `.env*` исключены из Git через `.gitignore`. Сессии OAuth и ключи в репозиторий не добавляются.

**Вариант с OAuth (рекомендуется для интерактивной работы):**

```bash
opencode mcp add render --url https://mcp.render.com/mcp
# затем в OpenCode: /mcps → render → войти, либо:
opencode mcp auth render
```

**Вариант с API-ключом Render:**

1. Создайте ключ в Render Dashboard → Account Settings → API Keys.
2. Задайте переменную окружения процесса OpenCode, не записывая её в файлы репозитория:
   ```powershell
   $env:RENDER_API_KEY = "<ваш Render API key>"
   ```
3. Скопируйте `opencode.json.example` в `opencode.json` (файл в `.gitignore`) или добавьте блок `mcp.servers.render` в существующий конфиг.

## Использование

- Главная страница `/` рассказывает о сервисе и ведёт на `/event-types`.
- Гость выбирает тип события на `/event-types`, открывает календарь, выбирает свободный слот и создаёт бронирование.
- Владелец создаёт типы событий в `/owner` и видит предстоящие бронирования в своём кабинете (а также на `/bookings/upcoming`).
- Пересекающиеся бронирования любых типов событий отклоняются с сообщением о конфликте; бронирование встык разрешено.

---

<details>
<summary>Автоматические тесты Хекслета</summary>

Тесты запускаются на каждый коммит. За запуск отвечает файл `.github/workflows/hexlet-check.yml` — не удаляйте и не переименовывайте ни его, ни репозиторий.

</details>

## О Хекслете

[Хекслет](https://ru.hexlet.io/) — школа программирования: авторские программы обучения с практикой, поддержкой наставников и реальными проектами, которые остаются в резюме. Этот репозиторий — один из таких проектов.
