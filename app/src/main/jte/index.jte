@import hexlet.code.app.dto.HomePage

@param HomePage page

@template.layout.page(
    page = page,
    content = @`
        <div class="mb-8">
            <h1 class="text-3xl font-semibold">Типы встреч</h1>
            <p class="mt-2 text-slate-600">Выберите тип встречи и запишитесь на свободное время. Запись доступна без регистрации.</p>
        </div>
        @if(page.getEventTypes().isEmpty())
            <div class="rounded-xl border border-dashed border-slate-300 bg-white p-8 text-center">
                <p class="text-slate-600">Пока нет ни одного типа встречи.</p>
                <a href="/owner" class="mt-4 inline-block rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-700">Создать в кабинете владельца</a>
            </div>
        @else
            <div class="grid gap-4 sm:grid-cols-2">
                @for(var type : page.getEventTypes())
                    <a href="/event-types/${type.getId()}" class="block rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition hover:border-slate-400 hover:shadow">
                        <div class="flex items-start justify-between gap-3">
                            <h2 class="text-lg font-semibold">${type.getTitle()}</h2>
                            <span class="shrink-0 rounded-full bg-slate-100 px-2.5 py-1 text-xs font-medium text-slate-700">${type.getDurationMinutes()} мин</span>
                        </div>
                        @if(!type.getDescription().isBlank())
                            <p class="mt-2 text-sm text-slate-600">${type.getDescription()}</p>
                        @endif
                        <span class="mt-4 inline-block text-sm font-medium text-blue-700">Выбрать время →</span>
                    </a>
                @endfor
            </div>
        @endif
    `
)
