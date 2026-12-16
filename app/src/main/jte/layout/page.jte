@import gg.jte.Content
@import hexlet.code.app.dto.BasePage

@param Content content
@param BasePage page = null

<!doctype html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Календарь звонков</title>
    <link href="/css/main.css" rel="stylesheet" />
</head>
<body class="min-h-screen bg-slate-50 text-slate-900">
<header class="border-b border-slate-200 bg-white">
    <nav class="mx-auto flex max-w-5xl flex-wrap items-center justify-between gap-3 px-4 py-3">
        <a href="/" class="text-xl font-semibold text-slate-900">Календарь звонков</a>
        <div class="flex items-center gap-4 text-sm font-medium">
            <a href="/" class="text-slate-600 hover:text-slate-900">Типы встреч</a>
            <a href="/owner" class="text-slate-600 hover:text-slate-900">Кабинет владельца</a>
        </div>
    </nav>
</header>
<main class="mx-auto max-w-5xl px-4 py-8">
    @if(page != null && page.getFlash() != null)
        <div role="alert" class="mb-6 rounded-lg border px-4 py-3 ${
            "success".equals(page.getFlashType())
                ? "border-emerald-200 bg-emerald-50 text-emerald-800"
                : "border-red-200 bg-red-50 text-red-800"
        }">
            ${page.getFlash()}
        </div>
    @endif
    ${content}
</main>
</body>
</html>
