@import hexlet.code.app.dto.EventTypePage

@param EventTypePage page

@template.layout.page(
    page = page,
    content = @`
        <div class="mb-6">
            <a href="/" class="text-sm text-slate-500 hover:text-slate-900">← Все типы встреч</a>
            <h1 class="mt-2 text-3xl font-semibold">${page.getEventType().getTitle()}</h1>
            @if(!page.getEventType().getDescription().isBlank())
                <p class="mt-2 text-slate-600">${page.getEventType().getDescription()}</p>
            @endif
            <div class="mt-3 flex flex-wrap gap-2 text-sm text-slate-600">
                <span class="rounded-full bg-slate-100 px-3 py-1">Длительность: ${page.getDurationLabel()}</span>
                <span class="rounded-full bg-slate-100 px-3 py-1">Окно записи: ${page.getWindowLabel()}</span>
                <span class="rounded-full bg-slate-100 px-3 py-1">Часовой пояс: ${page.getTimezone()}</span>
            </div>
        </div>
        <div class="grid gap-4 md:grid-cols-2">
            @for(var day : page.getDays())
                <section class="rounded-xl border border-slate-200 p-4 shadow-sm ${day.isWorkDay() ? "bg-white" : "bg-slate-100"}">
                    <div class="flex items-baseline justify-between gap-2">
                        <h2 class="font-semibold">${day.getWeekdayLabel()}, ${day.getDateLabel()}</h2>
                        @if(!day.isWorkDay())
                            <span class="text-xs text-slate-500">выходной</span>
                        @endif
                    </div>
                    @if(!day.isWorkDay())
                        <p class="mt-2 text-sm text-slate-500">Выходной день</p>
                    @else
                        @if(day.getSlots().isEmpty())
                            <p class="mt-2 text-sm text-slate-500">Свободного времени нет</p>
                        @else
                            <div class="mt-3 flex flex-wrap gap-2">
                                @for(var slot : day.getSlots())
                                    <a href="${slot.getBookPath()}" class="rounded-lg border border-blue-200 bg-blue-50 px-3 py-1.5 text-sm font-medium text-blue-800 hover:border-blue-500 hover:bg-blue-100">${slot.getStartLabel()}</a>
                                @endfor
                            </div>
                        @endif
                    @endif
                </section>
            @endfor
        </div>
    `
)
