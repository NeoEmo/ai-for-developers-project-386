@import hexlet.code.app.dto.OwnerPage

@param OwnerPage page
@param String csrfToken

@template.layout.page(
	page = page,
	content = @`
		<div class="mx-auto max-w-6xl px-4 py-10">
			<div class="flex flex-wrap items-end justify-between gap-4">
				<div>
					<h1 class="text-3xl font-bold tracking-tight text-slate-950">Кабинет владельца календаря</h1>
					<p class="mt-2 text-slate-600">Владелец календаря предопределён, вход не требуется.</p>
				</div>
				<a href="/bookings/upcoming" class="rounded-xl border border-slate-200 bg-white px-4 py-2 text-sm font-semibold text-slate-900 transition hover:bg-slate-50">Предстоящие бронирования</a>
			</div>

			<section class="mt-8 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
				<h2 class="text-xl font-bold text-slate-900">Новый тип события</h2>
				@if(!page.getErrors().isEmpty())
					<div role="alert" class="mt-4 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">
						<ul class="list-inside list-disc space-y-1">
							@for(var error : page.getErrors())
								<li>${error}</li>
							@endfor
						</ul>
					</div>
				@endif
				<form action="/owner/event-types" method="post" class="mt-5 space-y-4">
					<input type="hidden" name="_csrf" value="${csrfToken}">
					<div>
						<label for="title" class="block text-sm font-medium text-slate-700">Название</label>
						<input id="title" name="title" type="text" required maxlength="200" value="${page.getFormTitle()}" class="mt-1 w-full rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm focus:border-orange-400 focus:outline-none focus:ring-2 focus:ring-orange-100">
					</div>
					<div>
						<label for="description" class="block text-sm font-medium text-slate-700">Описание</label>
						<textarea id="description" name="description" maxlength="2000" rows="3" class="mt-1 w-full rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm focus:border-orange-400 focus:outline-none focus:ring-2 focus:ring-orange-100">${page.getFormDescription()}</textarea>
					</div>
					<div>
						<label for="durationMinutes" class="block text-sm font-medium text-slate-700">Длительность, минут</label>
						<input id="durationMinutes" name="durationMinutes" type="number" required min="30" max="240" step="30" value="${page.getFormDuration()}" class="mt-1 w-full rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm focus:border-orange-400 focus:outline-none focus:ring-2 focus:ring-orange-100">
						<p class="mt-1 text-xs text-slate-500">От 30 до 240 минут, кратно 30.</p>
					</div>
					<button type="submit" class="cursor-pointer rounded-xl bg-orange-500 px-5 py-3 text-sm font-semibold text-white transition hover:bg-orange-600">Создать тип события</button>
				</form>
			</section>

			<section class="mt-8">
				<h2 class="text-xl font-bold text-slate-900">Типы событий</h2>
				@if(page.getEventTypes().isEmpty())
					<p class="mt-3 text-slate-600">Типов событий пока нет.</p>
				@else
					<div class="mt-3 overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm">
						<table class="min-w-full divide-y divide-slate-200 text-sm">
							<thead class="bg-slate-50">
								<tr>
									<th class="px-4 py-3 text-left font-medium text-slate-500">ID</th>
									<th class="px-4 py-3 text-left font-medium text-slate-500">Название</th>
									<th class="px-4 py-3 text-left font-medium text-slate-500">Описание</th>
									<th class="px-4 py-3 text-left font-medium text-slate-500">Длительность</th>
									<th class="px-4 py-3 text-left font-medium text-slate-500">Ссылка</th>
								</tr>
							</thead>
							<tbody class="divide-y divide-slate-100">
								@for(var type : page.getEventTypes())
									<tr>
										<td class="px-4 py-3 text-slate-600">${type.getId()}</td>
										<td class="px-4 py-3 font-medium text-slate-900">${type.getTitle()}</td>
										<td class="px-4 py-3 text-slate-600">${type.getDescription()}</td>
										<td class="px-4 py-3 text-slate-600">${type.getDurationMinutes()} мин</td>
										<td class="px-4 py-3"><a href="/event-types/${type.getId()}" class="font-medium text-orange-600 hover:underline">Открыть</a></td>
									</tr>
								@endfor
							</tbody>
						</table>
					</div>
				@endif
			</section>

			<section class="mt-8">
				<h2 class="text-xl font-bold text-slate-900">Предстоящие бронирования</h2>
				@if(page.getUpcomingBookings().isEmpty())
					<p class="mt-3 text-slate-600">Предстоящих бронирований нет.</p>
				@else
					<div class="mt-3 overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm">
						<table class="min-w-full divide-y divide-slate-200 text-sm">
							<thead class="bg-slate-50">
								<tr>
									<th class="px-4 py-3 text-left font-medium text-slate-500">Тип события</th>
									<th class="px-4 py-3 text-left font-medium text-slate-500">Дата и время</th>
									<th class="px-4 py-3 text-left font-medium text-slate-500">Гость</th>
									<th class="px-4 py-3 text-left font-medium text-slate-500">Email</th>
								</tr>
							</thead>
							<tbody class="divide-y divide-slate-100">
								@for(var booking : page.getUpcomingBookings())
									<tr>
										<td class="px-4 py-3 font-medium text-slate-900">${booking.getEventTypeTitle()}</td>
										<td class="px-4 py-3 text-slate-600">${booking.getSlotLabel()}</td>
										<td class="px-4 py-3 text-slate-600">${booking.getGuestName()}</td>
										<td class="px-4 py-3 text-slate-600">${booking.getGuestEmail()}</td>
									</tr>
								@endfor
							</tbody>
						</table>
					</div>
				@endif
			</section>
		</div>
	`
)
