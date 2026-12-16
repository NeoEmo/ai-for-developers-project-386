@import hexlet.code.app.dto.ErrorPage

@param ErrorPage page

@template.layout.page(
    page = page,
    content = @`
        <div class="mx-auto max-w-xl rounded-xl border border-slate-200 bg-white p-8 text-center shadow-sm">
            <p class="text-sm font-medium text-slate-500">Ошибка ${page.getStatus()}</p>
            <h1 class="mt-2 text-2xl font-semibold">Что-то пошло не так</h1>
            <p class="mt-3 text-slate-600">${page.getMessage()}</p>
            @if(page.getBackUrl() != null)
                <a href="${page.getBackUrl()}" class="mt-6 inline-block rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-700">${page.getBackLabel()}</a>
            @endif
        </div>
    `
)
