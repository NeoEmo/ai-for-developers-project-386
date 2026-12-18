@import hexlet.code.app.dto.NewBookingPage

@param NewBookingPage page
@param String csrfToken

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

				<section class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
					<div class="flex items-start justify-between gap-4">
						<h2 class="text-xl font-bold text-slate-900">Подтверждение бронирования</h2>
						<a href="${page.getChangeUrl()}" class="rounded-xl border border-slate-200 px-4 py-2 text-sm font-semibold text-slate-900 transition hover:bg-slate-50">Изменить</a>
					</div>
					@if(!page.getErrors().isEmpty())
						<div role="alert" class="mt-4 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">
							<ul class="list-inside list-disc space-y-1">
								@for(var error : page.getErrors())
									<li>${error}</li>
								@endfor
							</ul>
						</div>
					@endif
					<form action="/event-types/${page.getEventType().getId()}/book" method="post" class="mt-6 space-y-4">
						<input type="hidden" name="_csrf" value="${csrfToken}">
						<input type="hidden" name="start" value="${page.getStart().toString()}">
						<div>
							<label for="guestName" class="sr-only">Имя</label>
							<input id="guestName" name="guestName" type="text" required maxlength="200" placeholder="Имя" value="${page.getGuestName()}" class="block w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-900 placeholder:text-slate-400 focus:border-orange-400 focus:outline-none focus:ring-2 focus:ring-orange-100">
						</div>
						<div>
							<label for="guestEmail" class="sr-only">Email</label>
							<input id="guestEmail" name="guestEmail" type="email" required maxlength="254" placeholder="Email" value="${page.getGuestEmail()}" class="block w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-900 placeholder:text-slate-400 focus:border-orange-400 focus:outline-none focus:ring-2 focus:ring-orange-100">
						</div>
						<button type="submit" class="mt-2 w-full cursor-pointer rounded-xl bg-orange-500 px-4 py-3 text-sm font-semibold text-white transition hover:bg-orange-600">Подтвердить бронирование</button>
					</form>
				</section>
			</div>
		</div>
	`
)
