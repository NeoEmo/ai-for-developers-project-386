@import hexlet.code.app.dto.UpcomingEventsPage

@param UpcomingEventsPage page

@template.layout.page(
	page = page,
	content = @`
		<div class="mx-auto max-w-6xl px-4 py-10">
			<h1 class="text-3xl font-bold tracking-tight text-slate-950">Предстоящие бронирования</h1>
			@if(page.getEvents().isEmpty())
				<div class="mt-6 rounded-2xl border border-dashed border-slate-300 bg-white p-10 text-center text-slate-600">
					Предстоящих бронирований пока нет.
				</div>
			@else
				<div class="mt-6 space-y-4">
					@for(var event : page.getEvents())
						<article class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
							<h2 class="text-base font-bold text-slate-900">${event.getGuestName()}</h2>
							<p class="mt-1 text-sm text-slate-600">${event.getGuestEmail()}</p>
							<p class="mt-3 text-sm text-slate-600">Слот: ${event.getSlotText()}</p>
							<p class="mt-1 text-sm text-slate-500">Создано: ${event.getCreatedText()}</p>
						</article>
					@endfor
				</div>
			@endif
		</div>
	`
)
