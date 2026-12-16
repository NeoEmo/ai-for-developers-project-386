@import hexlet.code.app.dto.NewBookingPage

@param NewBookingPage page
@param String csrfToken

@template.layout.page(
    page = page,
    content = @`
        <div class="mx-auto max-w-xl">
            <a href="/event-types/${page.getEventType().getId()}" class="text-sm text-slate-500 hover:text-slate-900">← К выбору времени</a>
            <h1 class="mt-2 text-3xl font-semibold">Запись на встречу</h1>
            <div class="mt-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
                <p class="text-lg font-medium">${page.getEventType().getTitle()}</p>
                <p class="mt-1 text-slate-700">${page.getSlotLabel()}</p>
                <p class="mt-1 text-sm text-slate-500">Длительность: ${page.getEventType().getDurationMinutes()} мин</p>
            </div>
            @if(!page.getErrors().isEmpty())
                <div class="mt-4 rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-800">
                    <ul class="list-inside list-disc">
                        @for(var error : page.getErrors())
                            <li>${error}</li>
                        @endfor
                    </ul>
                </div>
            @endif
            <form action="/event-types/${page.getEventType().getId()}/book" method="post" class="mt-6 space-y-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <input type="hidden" name="start" value="${page.getStart().toString()}">
                <div>
                    <label for="guestName" class="block text-sm font-medium">Имя</label>
                    <input id="guestName" name="guestName" type="text" required maxlength="200" value="${page.getGuestName()}" class="mt-1 w-full rounded-lg border-slate-300">
                </div>
                <div>
                    <label for="guestEmail" class="block text-sm font-medium">Email</label>
                    <input id="guestEmail" name="guestEmail" type="email" required maxlength="254" value="${page.getGuestEmail()}" class="mt-1 w-full rounded-lg border-slate-300">
                </div>
                <button type="submit" class="w-full cursor-pointer rounded-lg bg-blue-700 px-4 py-2 text-sm font-medium text-white hover:bg-blue-600">Записаться</button>
            </form>
        </div>
    `
)
