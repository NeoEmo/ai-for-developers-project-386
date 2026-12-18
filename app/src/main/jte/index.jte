@import hexlet.code.app.dto.HomePage

@param HomePage page

@template.layout.page(
	page = page,
	content = @`
		<div class="min-h-[calc(100vh-8rem)] bg-gradient-to-br from-sky-200 via-slate-50 to-orange-100">
			<div class="mx-auto grid max-w-6xl gap-12 px-4 py-20 lg:grid-cols-[minmax(0,1.15fr)_minmax(0,1fr)] lg:items-start">
				<div>
					<span class="inline-flex rounded-full bg-white/80 px-4 py-2 text-xs font-semibold uppercase tracking-[0.12em] text-slate-600 shadow-sm">Быстрое бронирование звонка</span>
					<h1 class="mt-8 text-6xl font-bold tracking-tight text-slate-950">Calendar</h1>
					<p class="mt-6 max-w-xl text-xl leading-relaxed text-slate-600">Один экран, понятные слоты, быстрое бронирование. Выберите время и забронируйте звонок без лишних шагов.</p>
					<a href="/event-types" class="cta-book relative isolate mt-10 inline-flex items-center gap-3 overflow-hidden rounded-xl bg-orange-500 px-8 py-4 text-lg font-semibold text-white">
						<span class="relative z-10">Забронировать</span>
						<span aria-hidden="true" class="cta-arrow relative z-10">→</span>
					</a>
				</div>
				<div class="rounded-2xl border border-white/70 bg-white/85 p-8 shadow-xl backdrop-blur">
					<h2 class="text-2xl font-bold text-slate-900">Что доступно прямо сейчас</h2>
					<ul class="mt-6 space-y-4 text-slate-600">
						<li>• Фиксированные 30-минутные слоты с 09:00 до 18:00.</li>
						<li>• Проверка конфликта при бронировании.</li>
						<li>• Просмотр предстоящих бронирований в отдельном разделе.</li>
					</ul>
				</div>
			</div>
		</div>
	`
)
