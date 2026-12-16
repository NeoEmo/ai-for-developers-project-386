@import hexlet.code.app.dto.EventTypePage

@param EventTypePage page

@template.layout.page(
	page = page,
	content = @`
		<div class="mx-auto max-w-6xl px-4 py-10">
			<h1 class="text-3xl font-bold tracking-tight text-slate-950">${page.getEventType().getTitle()}</h1>
			<div class="mt-8 grid gap-6 lg:grid-cols-[300px_minmax(0,1fr)_320px]">
				<aside class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
					<h2 class="text-lg font-bold text-slate-900">Информация</h2>
					<div class="mt-5 space-y-4">
						<div class="rounded-xl bg-slate-100/80 px-4 py-3.5">
							<p class="text-sm text-slate-500">Выбранная дата</p>
							<p class="mt-1 text-sm font-medium text-slate-900">${page.getSelectedDateLabel()}</p>
						</div>
						<div class="rounded-xl bg-slate-100/80 px-4 py-3.5">
							<p class="text-sm text-slate-500">Выбранное время</p>
							<p class="mt-1 text-sm font-medium text-slate-900">${page.getSelectedTimeLabel()}</p>
						</div>
						<div class="rounded-xl bg-slate-100/80 px-4 py-3.5">
							<p class="text-sm text-slate-500">Свободно</p>
							<p class="mt-1 text-sm font-medium text-slate-900">${page.getFreeCount()}</p>
						</div>
						<div class="rounded-xl bg-slate-100/80 px-4 py-3.5">
							<p class="text-sm text-slate-500">Длительности в дне</p>
							<p class="mt-1 text-sm font-medium text-slate-900">${page.getDayDurationLabel()}</p>
						</div>
					</div>
				</aside>

				<section class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
					<div class="flex items-center justify-between gap-4">
						<h2 class="text-lg font-bold text-slate-900">Календарь</h2>
						<div class="flex items-center gap-2">
							<a href="${page.getPrevMonthLink()}" class="flex h-9 w-9 items-center justify-center rounded-xl border border-slate-200 text-slate-600 transition hover:bg-slate-50" aria-label="Предыдущий месяц">←</a>
							<a href="${page.getNextMonthLink()}" class="flex h-9 w-9 items-center justify-center rounded-xl border border-slate-200 text-slate-600 transition hover:bg-slate-50" aria-label="Следующий месяц">→</a>
						</div>
					</div>
					<p class="mt-4 text-sm font-medium text-slate-800">${page.getMonthLabel()}</p>
					<div class="mt-4 grid grid-cols-7 gap-2 text-center text-xs font-medium text-slate-500">
						<span>Пн</span><span>Вт</span><span>Ср</span><span>Чт</span><span>Пт</span><span>Сб</span><span>Вс</span>
					</div>
					<div class="mt-2 grid grid-cols-7 gap-2">
						@for(var day : page.getDays())
							@if(day.isSelectable())
								<a href="${day.getLink()}" class="flex h-14 flex-col items-center justify-center rounded-xl border text-center transition ${
									day.isSelected()
										? "border-orange-400 bg-orange-50 text-slate-900 shadow-sm"
										: "border-transparent bg-slate-50 text-slate-900 hover:border-orange-200 hover:bg-orange-50/50"
								}">
									<span class="text-sm font-semibold">${day.getDayLabel()}</span>
									@if(!day.getCountLabel().isEmpty())
										<span class="mt-0.5 text-[10px] leading-none ${
											day.isSelected() ? "font-medium text-orange-600" : "text-slate-500"
										}">${day.getCountLabel()}</span>
									@endif
								</a>
							@else
								<div class="flex h-14 flex-col items-center justify-center rounded-xl border border-transparent text-slate-400 ${
									day.isCurrentMonth() ? "bg-slate-50/60" : "opacity-40"
								}">
									<span class="text-sm">${day.getDayLabel()}</span>
								</div>
							@endif
						@endfor
					</div>
				</section>

				<aside class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
					<h2 class="text-lg font-bold text-slate-900">Статус слотов</h2>
					@if(!page.isDateSelected())
						<div class="mt-5 rounded-xl bg-slate-100/80 px-4 py-4 text-sm text-slate-600">Выберите дату в календаре.</div>
					@else
						@if(page.getSlotStatuses().isEmpty())
							<div class="mt-5 rounded-xl bg-slate-100/80 px-4 py-4 text-sm text-slate-600">На эту дату нет слотов.</div>
						@else
							<div class="mt-5 max-h-[430px] space-y-2 overflow-y-auto pr-1">
								@for(var slot : page.getSlotStatuses())
									@if(slot.isAvailable())
										<a href="${slot.getLink()}" class="flex items-center justify-between gap-2 rounded-xl border px-4 py-3 text-sm transition ${
											slot.isSelected()
												? "border-orange-400 bg-orange-50 text-slate-900"
												: "border-slate-200 bg-white text-slate-700 hover:border-orange-200"
										}">
											<span>${slot.getTimeLabel()}</span>
											<span class="font-semibold text-slate-900">${slot.getStatusLabel()}</span>
										</a>
									@else
										<div class="flex items-center justify-between gap-2 rounded-xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-400">
											<span>${slot.getTimeLabel()}</span>
											<span class="font-medium">${slot.getStatusLabel()}</span>
										</div>
									@endif
								@endfor
							</div>
						@endif
					@endif
					<div class="mt-6 grid grid-cols-2 gap-3">
						<a href="/event-types" class="rounded-xl border border-slate-200 bg-white px-4 py-3 text-center text-sm font-semibold text-slate-900 transition hover:bg-slate-50">Назад</a>
						@if(page.getContinueUrl() != null)
							<a href="${page.getContinueUrl()}" class="rounded-xl bg-orange-500 px-4 py-3 text-center text-sm font-semibold text-white transition hover:bg-orange-600">Продолжить</a>
						@else
							<span class="rounded-xl bg-orange-200 px-4 py-3 text-center text-sm font-semibold text-white">Продолжить</span>
						@endif
					</div>
				</aside>
			</div>
		</div>
	`
)
