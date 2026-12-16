# JTE-шаблоны и веб-слой

Референс: `java-project-72/app` (JTE-шаблоны, page-DTO, layout, flash, Tailwind).
Адаптировано под Spring Boot 4 + `jte-spring-boot-starter-4`, пакет `hexlet.code.app`, шаблоны в `app/src/main/jte`.

## 1. Главное отличие от референса

`java-project-72` — это Javalin + ручной `TemplateEngine`. В текущем проекте — Spring Boot + JTE starter:

- шаблоны по умолчанию лежат в `src/main/jte` (то есть `app/src/main/jte`);
- `jte-spring-boot-starter-4` сам регистрирует `ViewResolver` и `TemplateEngine`;
- контроллер возвращает **имя шаблона без `.jte`** (например `"urls/show"`), а данные кладёт в `Model`;
- расширение `.jte` можно не указывать; суффикс настраивается `gg.jte.template-suffix`.

Таблица адаптации:

| Javalin (`java-project-72`) | Spring Boot + JTE (текущий проект) |
|---|---|
| `App.getApp()` и ручные маршруты | `@Controller` / `@RestController` |
| `ctx.render("urls/show.jte", Map.of("page", page))` | `model.addAttribute("page", page); return "urls/show";` |
| `ctx.consumeSessionAttribute("flash")` | `RedirectAttributes.addFlashAttribute` + перенос в `BasePage` |
| `ctx.redirect(NamedRoutes.getUrlIdPath(id))` | `return "redirect:/urls/" + id;` |
| `ctx.pathParamAsClass("id", Long.class)` | `@PathVariable Long id` |
| `ctx.formParam("url")` | `@RequestParam` или `@ModelAttribute` |
| ручные JDBC-репозитории | Spring Data JPA |
| `JavalinTest` | `MockMvc` (`@SpringBootTest` + `@AutoConfigureMockMvc`) |
| `src/main/resources/templates` | `src/main/jte` |
| `@source "../../src/main/resources/templates"` | `@source "../../src/main/jte"` |

Не тащить в Spring-проект: `io.javalin.*`, `ctx`, `JavalinTest`, `App.getApp()`, ручной `HikariDataSource` в контроллерах.

## 2. Page-DTO

Пакет `hexlet.code.app.dto`:

```java
package hexlet.code.app.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BasePage {
    private String flash;
    private String flashType;
}
```

```java
package hexlet.code.app.dto;

import hexlet.code.app.model.Url;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UrlsPage extends BasePage {
    private List<Url> urls;
}
```

```java
package hexlet.code.app.dto;

import hexlet.code.app.model.Url;
import hexlet.code.app.model.UrlCheck;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UrlPage extends BasePage {
    private Url url;
    private List<UrlCheck> checks;
}
```

Правила:
- `BasePage` содержит общие поля страницы (`flash`, `flashType`).
- Каждая страница имеет свой page-DTO-наследник.
- В модель кладётся под именем `page`.
- Наследники используют `@Getter @AllArgsConstructor`; поля `BasePage` заполняются сеттерами.

## 3. Layout

`app/src/main/jte/layout/page.jte`:

```jte
@import gg.jte.Content
@import hexlet.code.app.dto.BasePage

@param Content content
@param BasePage page = null

<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link href="/css/main.css" rel="stylesheet" />
    <title>Календарь звонков</title>
</head>
<body>
<header>
    <nav class="rounded bg-gray-900 px-4 py-2">
        <a href="/" class="text-2xl text-white font-light">Главная</a>
    </nav>
</header>
<main class="mx-auto max-w-3xl p-6">
    @if(page != null && page.getFlash() != null)
        <div role="alert" class="rounded border p-3 ${
            "success".equals(page.getFlashType())
                ? "border-green-300 bg-green-50 text-green-700"
                : "border-red-300 bg-red-50 text-red-700"
        }">
            ${page.getFlash()}
        </div>
    @endif
    ${content}
</main>
</body>
</html>
```

- `@param Content content` — содержимое страницы.
- `@param BasePage page = null` — page-DTO для flash и общих данных.
- `${content}` вставляется как готовый JTE-контент.
- `@if(...) ... @endif`, `@for(...) ... @endfor`.

## 4. Страницы

`app/src/main/jte/index.jte`:

```jte
@import hexlet.code.app.dto.BasePage

@param BasePage page

@template.layout.page(
    page = page,
    content = @`
        <div class="mx-auto max-w-3xl rounded-lg border border-gray-200 bg-gray-50 p-10">
            <h1 class="text-4xl font-light">Календарь звонков</h1>
            <form action="/urls" method="post" class="mt-6 flex flex-wrap items-start gap-3">
                <input type="text" name="url" class="w-full rounded text-lg" placeholder="https://example.com">
                <input type="submit" class="cursor-pointer rounded bg-blue-600 px-8 py-2 text-lg font-medium text-white uppercase" value="Проверить">
            </form>
        </div>
    `
)
```

`app/src/main/jte/urls/showAll.jte`:

```jte
@import hexlet.code.app.dto.UrlsPage
@import java.time.format.DateTimeFormatter

@param UrlsPage page

@template.layout.page(
    page = page,
    content = @`
        <h1>Сайты</h1>
        <div class="overflow-x-auto">
            <table class="min-w-full border-collapse border border-gray-300">
                <thead>
                    <tr class="bg-gray-50">
                        <th class="text-left font-medium px-4 py-2">ID</th>
                        <th class="text-left font-medium px-4 py-2">Имя</th>
                        <th class="text-left font-medium px-4 py-2">Дата</th>
                    </tr>
                </thead>
                <tbody>
                @for(var url : page.getUrls())
                    <tr class="odd:bg-white even:bg-gray-50">
                        <td class="border border-gray-300 px-4 py-2">${url.getId()}</td>
                        <td class="border border-gray-300 px-4 py-2">
                            <a href="/urls/${url.getId()}">${url.getName()}</a>
                        </td>
                        <td class="border border-gray-300 px-4 py-2">
                            ${
                                url.getCreatedAt() != null
                                    ? url.getCreatedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                                    : ""
                            }
                        </td>
                    </tr>
                @endfor
                </tbody>
            </table>
        </div>
    `
)
```

Правила:
- JTE в HTML-режиме экранирует `${...}` автоматически. Не используй `@raw` для пользовательских данных.
- Для времени — `DateTimeFormatter` или форматирование в DTO/утилите.
- Формы: `action` и `method`, поля с `name`, подписи/`aria`/`label` по возможности.
- Условия и циклы: `@if/@else/@endif`, `@for/@endfor`.

## 5. Веб-контроллер для JTE

Пакет `hexlet.code.app.controller` (не `api.controller`), аннотация `@Controller`, метод возвращает имя шаблона.

```java
package hexlet.code.app.controller;

import hexlet.code.app.dto.BasePage;
import hexlet.code.app.dto.UrlsPage;
import hexlet.code.app.service.UrlService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/urls")
public class UrlPageController {
    private final UrlService urlService;

    public UrlPageController(UrlService urlService) {
        this.urlService = urlService;
    }

    @GetMapping
    public String showAll(Model model) {
        var page = new UrlsPage(urlService.findAll());
        applyFlash(model, page);
        model.addAttribute("page", page);
        return "urls/showAll";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model) {
        var page = urlService.buildPage(id);
        applyFlash(model, page);
        model.addAttribute("page", page);
        return "urls/show";
    }

    @PostMapping
    public String create(
            @RequestParam String url,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (url == null || url.isBlank()) {
            var page = new BasePage();
            page.setFlash("Некорректный URL");
            page.setFlashType("error");
            model.addAttribute("page", page);
            return "index";
        }

        var saved = urlService.create(url);
        redirectAttributes.addFlashAttribute("flash", "Страница успешно добавлена");
        redirectAttributes.addFlashAttribute("flashType", "success");
        return "redirect:/urls/" + saved.getId();
    }

    private void applyFlash(Model model, BasePage page) {
        page.setFlash((String) model.getAttribute("flash"));
        page.setFlashType((String) model.getAttribute("flashType"));
    }
}
```

Правила:
- View name — без `.jte`: `"urls/showAll"`, `"index"`.
- Данные — через `model.addAttribute("page", page)`.
- После POST — `redirect:` (PRG), flash через `RedirectAttributes`.
- На GET после редиректа flash-атрибуты уже в `Model`; перенеси их в `BasePage`.
- Для формы лучше отдельный form-DTO + `@ModelAttribute` + `BindingResult`, если полей много.
- Ошибки валидации — возвращай тот же шаблон с сообщением и корректным HTTP-статусом (например, 422/400).
- Веб-контроллеры не возвращают JSON и не используют `ResponseEntity` (для JSON — `api/controller`).

### CSRF для POST-форм

Если включён Spring Security, в каждую POST-форму добавь скрытое поле:

```jte
@param String csrfToken

<form action="/urls" method="post">
    <input type="hidden" name="_csrf" value="${csrfToken}">
    ...
</form>
```

В контроллере добавь токен в модель (`import org.springframework.security.web.csrf.CsrfToken;`):

```java
@GetMapping
public String showAll(Model model, CsrfToken csrfToken) {
    model.addAttribute("csrfToken", csrfToken.getToken());
    // ...
    return "urls/showAll";
}
```

Для stateless REST с JWT (без сессий/форм) CSRF обычно отключают — это отдельный случай, не путай с JTE-страницами.

## 6. NamedRoutes

Утилита для путей в `hexlet.code.app.utils`:

```java
package hexlet.code.app.utils;

public final class NamedRoutes {
    private NamedRoutes() {
    }

    public static String urlsPath() {
        return "/urls";
    }

    public static String urlPath(Long id) {
        return "/urls/" + id;
    }

    public static String urlChecksPath(Long id) {
        return "/urls/" + id + "/checks";
    }
}
```

- В `@GetMapping`/`@PostMapping` используй строковые константы или литералы (аннотации требуют константное выражение).
- `NamedRoutes` — для редиректов, ссылок и форм, чтобы пути не расползались.

## 7. Tailwind и статика

Структура (адаптировано из `java-project-72/app`):

```text
app/
├─ assets/css/source.css
├─ package.json
└─ src/main/resources/static/css/main.css   # результат сборки
```

`app/assets/css/source.css`:

```css
@import "tailwindcss";
@plugin "@tailwindcss/forms";

@source "../../src/main/jte";
```

`app/package.json`:

```json
{
  "name": "app",
  "private": true,
  "scripts": {
    "build:css": "tailwindcss --input assets/css/source.css --output src/main/resources/static/css/main.css --minify",
    "watch:css": "tailwindcss --input assets/css/source.css --output src/main/resources/static/css/main.css --watch"
  },
  "devDependencies": {
    "@tailwindcss/cli": "^4.3.3",
    "@tailwindcss/forms": "^0.5.11",
    "tailwindcss": "^4.3.3"
  }
}
```

- Подключение в layout: `<link href="/css/main.css" rel="stylesheet" />`.
- Запуск сборки: `npm ci && npm run build:css` (или `watch:css` в dev).
- Если Tailwind не согласован в Plan — не добавляй `package.json`; используй обычный CSS в `app/src/main/resources/static/css/`.
- Makefile с `setup`/`start`/`test` можно добавить по образцу `java-project-72`, но только если нужно и согласовано.

## 8. Конфигурация JTE

`application-dev.yaml`:

```yaml
gg:
  jte:
    development-mode: true
```

`application-prod.yaml`:

```yaml
gg:
  jte:
    development-mode: false
    use-precompiled-templates: true
```

- В dev шаблоны перекомпилируются на лету (нужен JDK).
- В prod — только precompiled-шаблоны; плагин `gg.jte.gradle` уже генерирует их при сборке.
- Сгенерированные классы/каталог `jte-classes` не коммитить (добавить в `.gitignore`, если ещё нет).
- Файл `app/src/main/jte/.jteroot` — необязательный маркер корня шаблонов; сборке Spring Boot не обязателен.

## 9. Тесты JTE-страниц

```java
package hexlet.code.app;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
class UrlPageTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void testMainPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Календарь звонков")));
    }
}
```

- Проверяй статус, имя view, ключевые фрагменты HTML.
- Для сложной вёрстки можно парсить HTML через Jsoup (если зависимость согласована).
- Для POST с CSRF — используй `csrf()` post-processor из `spring-security-test`.
- Профиль `test` должен поднимать H2 in-memory и не требовать внешних сервисов.

## 10. Чего не копировать слепо из java-project-72

- Это Javalin: не переносить `io.javalin.*`, `Context`, `JavalinTest`, `App.getApp()`.
- Не использовать ручные JDBC-репозитории и `HikariDataSource` в контроллерах — в Spring Boot это Spring Data JPA.
- Не класть шаблоны в `src/main/resources/templates` — в текущем проекте `app/src/main/jte`.
- Не возвращать `Map.of("page", page)` из контроллера — используй `Model` и имя шаблона.
- Не забывать про CSRF в POST-формах при включённом Spring Security.
- Не выводить пользовательские данные через `@raw`.
