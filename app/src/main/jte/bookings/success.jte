@import hexlet.code.app.dto.BookingSuccessPage

@param BookingSuccessPage page

@template.layout.page(
	page = page,
	content = @`
		<div class="mx-auto max-w-6xl px-4 py-10">
			<h1 class="text-3xl font-bold tracking-tight text-slate-950">${page.getEventType().getTitle()}</h1>
			<div class="mt-8 grid gap-6 lg:grid-cols-[360px_minmax(0,1fr)]">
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
				<section class="min-h-[280px] rounded-2xl border border-slate-200 bg-slate-100/70 p-6 shadow-sm">
					<h2 class="text-center text-2xl font-bold text-slate-900">Бронирование подтверждено. До встречи!</h2>
					<a href="${page.getBookMoreUrl()}" class="mt-6 block w-full rounded-xl bg-orange-500 px-4 py-3 text-center text-sm font-semibold text-white transition hover:bg-orange-600">Забронировать еще</a>
				</section>
			</div>
		</div>
	`
)
