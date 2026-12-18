@import gg.jte.Content
@import hexlet.code.app.dto.BasePage

@param Content content
@param BasePage page = null

<!doctype html>
<html lang="ru">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>Calendar</title>
	<link href="/css/main.css" rel="stylesheet" />
</head>
<body class="min-h-screen bg-slate-50 text-slate-900 antialiased">
<header class="border-b border-slate-200 bg-white">
	<nav class="mx-auto flex h-16 max-w-6xl items-center justify-between px-4">
		<a href="/" class="logo-link flex items-center gap-2 text-lg font-bold tracking-tight text-slate-900">
			<span class="logo-icon inline-flex">
				<svg class="h-6 w-6 text-orange-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
					<rect x="3" y="4" width="18" height="18" rx="2"></rect>
					<path d="M16 2v4M8 2v4M3 10h18"></path>
				</svg>
			</span>
			<span class="logo-text">Calendar</span>
		</a>
		<div class="flex items-center gap-1 text-sm font-medium">
			<a href="/event-types" class="rounded-lg px-4 py-2 ${
				page != null && "booking".equals(page.getActiveNav())
					? "bg-slate-100 font-semibold text-slate-900"
					: "text-slate-600 hover:text-slate-900"
			}">Записаться</a>
			<a href="/bookings/upcoming" class="rounded-lg px-4 py-2 ${
				page != null && "upcoming".equals(page.getActiveNav())
					? "bg-slate-100 font-semibold text-slate-900"
					: "text-slate-600 hover:text-slate-900"
			}">Предстоящие события</a>
		</div>
	</nav>
</header>
<main class="flex-1">
	@if(page != null && page.getFlash() != null)
		<div class="mx-auto max-w-6xl px-4 pt-6">
			<div role="alert" class="rounded-xl border px-4 py-3 ${
				"success".equals(page.getFlashType())
					? "border-emerald-200 bg-emerald-50 text-emerald-800"
					: "border-red-200 bg-red-50 text-red-800"
			}">
				${page.getFlash()}
			</div>
		</div>
	@endif
	${content}
</main>
</body>
</html>
