@import hexlet.code.app.dto.EventTypesPage

@param EventTypesPage page

@template.layout.page(
	page = page,
	content = @`
		<div class="mx-auto max-w-6xl px-4 py-10">
			<div class="mb-8">
				<h1 class="text-3xl font-bold tracking-tight text-slate-950">Выберите тип события</h1>
				<p class="mt-2 text-slate-600">Укажите подходящий формат — далее выберем удобное время.</p>
			</div>
			@if(page.getEventTypes().isEmpty())
				<div class="rounded-2xl border border-dashed border-slate-300 bg-white p-10 text-center">
					<p class="text-slate-600">Пока нет доступных типов событий.</p>
					<a href="/owner" class="mt-4 inline-flex rounded-xl bg-orange-500 px-5 py-3 text-sm font-semibold text-white hover:bg-orange-600">Создать тип события</a>
				</div>
			@else
				<div class="grid gap-4 md:grid-cols-2">
					@for(var type : page.getEventTypes())
						<a href="/event-types/${type.getId()}" class="flex flex-col rounded-2xl border border-slate-200 bg-white p-6 shadow-sm transition hover:-translate-y-0.5 hover:border-orange-300 hover:shadow-md">
							<div class="flex items-start justify-between gap-4">
								<h2 class="text-xl font-bold text-slate-900">${type.getTitle()}</h2>
								<span class="shrink-0 rounded-full bg-slate-100 px-3 py-1 text-xs font-medium text-slate-600">${type.getDurationMinutes()} мин</span>
							</div>
							@if(!type.getDescription().isBlank())
								<p class="mt-3 text-sm leading-relaxed text-slate-600">${type.getDescription()}</p>
							@endif
							<span class="mt-6 inline-flex items-center gap-2 text-sm font-semibold text-orange-600">Выбрать время →</span>
						</a>
					@endfor
				</div>
			@endif
		</div>
	`
)
