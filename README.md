# Календарь звонков


[![hexlet-check](https://github.com/NeoEmo/ai-for-developers-project-386/actions/workflows/hexlet-check.yml/badge.svg)](https://github.com/NeoEmo/ai-for-developers-project-386/actions)

Разработайте совместно с ИИ сервис для бронирования календаря

Учебный проект Хекслета: https://ru.hexlet.io/programs/ai-for-developers
Как это должно работать: https://files.hexlet.app/a/2ipc5m

Приложение развёрнуто на Render: https://calendar-booking-386.onrender.com

## Стек

- Java 25, Spring Boot 4.1.3, Gradle Kotlin DSL
- JTE + Tailwind CSS (без JavaScript)
- H2 (файловая локально, in-memory в Docker), Spring Data JPA
- OpenAPI Generator + TypeSpec, JUnit 5, MockMvc, Playwright, Docker

## Установка

<!-- Опишите установку: клонирование, зависимости, переменные окружения -->

```bash
git clone https://github.com/NeoEmo/ai-for-developers-project-386.git
cd ai-for-developers-project-386
mise install
mise run check   # все проверки, включая браузерный сценарий и Docker smoke
mise run run     # локальный запуск приложения (с предварительной сборкой CSS)
```

Данные хранятся в H2-базе в файле `app/data/calendar` (при запуске из каталога `app` — `./data/calendar`); чтобы сбросить данные, остановите приложение и удалите этот файл.

## Использование

<!-- Добавьте примеры запуска и запись asciinema — именно это смотрит работодатель -->

---

<details>
<summary>Автоматические тесты Хекслета</summary>

Тесты запускаются на каждый коммит. За запуск отвечает файл `.github/workflows/hexlet-check.yml` — не удаляйте и не переименовывайте ни его, ни репозиторий.

</details>

## О Хекслете

[Хекслет](https://ru.hexlet.io/) — школа программирования: авторские программы обучения с практикой, поддержкой наставников и реальными проектами, которые остаются в резюме. Этот репозиторий — один из таких проектов.
