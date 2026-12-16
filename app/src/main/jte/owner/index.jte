@import hexlet.code.app.dto.OwnerPage

@param OwnerPage page
@param String csrfToken

@template.layout.page(
    page = page,
    content = @`
        <div>
            <h1 class="text-3xl font-semibold">Кабинет владельца</h1>
            <p class="mt-2 text-slate-600">Владелец календаря предопределён, вход не требуется.</p>
        </div>

        <section class="mt-8 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <h2 class="text-xl font-semibold">Новый тип встречи</h2>
            @if(!page.getErrors().isEmpty())
                <div class="mt-4 rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-800">
                    <ul class="list-inside list-disc">
                        @for(var error : page.getErrors())
                            <li>${error}</li>
                        @endfor
                    </ul>
                </div>
            @endif
            <form action="/owner/event-types" method="post" class="mt-4 space-y-4">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <div>
                    <label for="title" class="block text-sm font-medium">Название</label>
                    <input id="title" name="title" type="text" required maxlength="200" value="${page.getFormTitle()}" class="mt-1 w-full rounded-lg border-slate-300">
                </div>
                <div>
                    <label for="description" class="block text-sm font-medium">Описание</label>
                    <textarea id="description" name="description" maxlength="2000" rows="3" class="mt-1 w-full rounded-lg border-slate-300">${page.getFormDescription()}</textarea>
                </div>
                <div>
                    <label for="durationMinutes" class="block text-sm font-medium">Длительность, минут</label>
                    <input id="durationMinutes" name="durationMinutes" type="number" required min="30" max="240" step="30" value="${page.getFormDuration()}" class="mt-1 w-full rounded-lg border-slate-300">
                    <p class="mt-1 text-xs text-slate-500">От 30 до 240 минут, кратно 30.</p>
                </div>
                <button type="submit" class="cursor-pointer rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-700">Создать тип встречи</button>
            </form>
        </section>

        <section class="mt-8">
            <h2 class="text-xl font-semibold">Типы встреч</h2>
            @if(page.getEventTypes().isEmpty())
                <p class="mt-3 text-slate-600">Типов встреч пока нет.</p>
            @else
                <div class="mt-3 overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
                    <table class="min-w-full divide-y divide-slate-200 text-sm">
                        <thead class="bg-slate-50">
                            <tr>
                                <th class="px-4 py-2 text-left font-medium text-slate-600">ID</th>
                                <th class="px-4 py-2 text-left font-medium text-slate-600">Название</th>
                                <th class="px-4 py-2 text-left font-medium text-slate-600">Описание</th>
                                <th class="px-4 py-2 text-left font-medium text-slate-600">Длительность</th>
                                <th class="px-4 py-2 text-left font-medium text-slate-600">Ссылка</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-slate-100">
                            @for(var type : page.getEventTypes())
                                <tr>
                                    <td class="px-4 py-2">${type.getId()}</td>
                                    <td class="px-4 py-2 font-medium">${type.getTitle()}</td>
                                    <td class="px-4 py-2 text-slate-600">${type.getDescription()}</td>
                                    <td class="px-4 py-2">${type.getDurationMinutes()} мин</td>
                                    <td class="px-4 py-2"><a href="/event-types/${type.getId()}" class="text-blue-700 hover:underline">Открыть</a></td>
                                </tr>
                            @endfor
                        </tbody>
                    </table>
                </div>
            @endif
        </section>

        <section class="mt-8">
            <h2 class="text-xl font-semibold">Предстоящие встречи</h2>
            @if(page.getUpcomingBookings().isEmpty())
                <p class="mt-3 text-slate-600">Предстоящих встреч нет.</p>
            @else
                <div class="mt-3 overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
                    <table class="min-w-full divide-y divide-slate-200 text-sm">
                        <thead class="bg-slate-50">
                            <tr>
                                <th class="px-4 py-2 text-left font-medium text-slate-600">Тип встречи</th>
                                <th class="px-4 py-2 text-left font-medium text-slate-600">Дата и время</th>
                                <th class="px-4 py-2 text-left font-medium text-slate-600">Гость</th>
                                <th class="px-4 py-2 text-left font-medium text-slate-600">Email</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-slate-100">
                            @for(var booking : page.getUpcomingBookings())
                                <tr>
                                    <td class="px-4 py-2 font-medium">${booking.getEventTypeTitle()}</td>
                                    <td class="px-4 py-2">${booking.getSlotLabel()}</td>
                                    <td class="px-4 py-2">${booking.getGuestName()}</td>
                                    <td class="px-4 py-2 text-slate-600">${booking.getGuestEmail()}</td>
                                </tr>
                            @endfor
                        </tbody>
                    </table>
                </div>
            @endif
        </section>
    `
)
