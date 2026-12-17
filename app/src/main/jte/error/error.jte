@import hexlet.code.app.dto.ErrorPage

@param ErrorPage page

@template.layout.page(
	page = page,
	content = @`
		<div class="mx-auto max-w-xl px-4 py-16">
			<div class="rounded-2xl border border-slate-200 bg-white p-8 text-center shadow-sm">
				<p class="text-sm font-medium text-orange-600">Ошибка ${page.getStatus()}</p>
				<h1 class="mt-2 text-2xl font-bold text-slate-900">Что-то пошло не так</h1>
				<p class="mt-3 text-slate-600">${page.getMessage()}</p>
				@if(page.getBackUrl() != null)
					<a href="${page.getBackUrl()}" class="mt-6 inline-flex rounded-xl bg-orange-500 px-5 py-3 text-sm font-semibold text-white transition hover:bg-orange-600">${page.getBackLabel()}</a>
				@endif
			</div>
		</div>
	`
)
