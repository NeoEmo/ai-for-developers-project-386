import { expect } from '@playwright/test';

export async function createEventType(page, { eventTypeTitle, eventTypeDescription, durationMinutes = 30 }) {
	await page.goto('/owner');
	await expect(page.getByRole('heading', { name: 'Кабинет владельца календаря' })).toBeVisible();
	await expect(page.getByRole('heading', { name: 'Новый тип события' })).toBeVisible();

	await page.getByLabel('Название').fill(eventTypeTitle);
	await page.getByLabel('Описание').fill(eventTypeDescription);
	await page.getByLabel('Длительность, минут').fill(String(durationMinutes));
	await page.getByRole('button', { name: 'Создать тип события' }).click();

	await expect(page).toHaveURL(/\/owner$/);
	await expect(page.getByRole('alert')).toContainText('Тип события создан');
	await expect(page.locator('tr', { hasText: eventTypeTitle })).toContainText(`${durationMinutes} мин`);
}

export async function selectEventTypeInCatalog(page, { eventTypeTitle, durationMinutes = 30 }) {
	const catalogCard = page.locator('a[href^="/event-types/"]', { hasText: eventTypeTitle });
	await expect(catalogCard).toContainText(`${durationMinutes} мин`);
	await catalogCard.click();

	await expect(page.getByRole('heading', { name: eventTypeTitle, exact: true })).toBeVisible();
}

export async function selectFirstAvailableSlot(page, { eventTypeTitle }) {
	await expect(page.getByRole('heading', { name: eventTypeTitle, exact: true })).toBeVisible();
	await expect(page.getByRole('heading', { name: 'Календарь' })).toBeVisible();
	await expect(page.getByText('Выберите дату в календаре.')).toBeVisible();

	const calendarSection = page.locator('section', {
		has: page.getByRole('heading', { name: 'Календарь' }),
	});
	const firstDateLink = calendarSection.locator('a[href*="date="]').first();
	await expect(firstDateLink).toBeVisible();
	const dateHref = await firstDateLink.getAttribute('href');
	const selectedDate = new URL(dateHref, page.url()).searchParams.get('date');
	expect(selectedDate).toMatch(/^\d{4}-\d{2}-\d{2}$/);
	await firstDateLink.click();

	const slotsSection = page.locator('aside', {
		has: page.getByRole('heading', { name: 'Статус слотов' }),
	});
	const firstFreeSlot = slotsSection.locator('a[href*="start="]').first();
	await expect(firstFreeSlot).toContainText('Свободно');
	const slotTime = (await firstFreeSlot.locator('span').first().innerText()).trim();
	await firstFreeSlot.click();

	return { selectedDate, slotTime };
}

export async function openBookingConfirmation(page) {
	const continueLink = page.getByRole('link', { name: 'Продолжить' });
	await expect(continueLink).toHaveAttribute('href', /\/book\?start=/);
	await continueLink.click();

	await expect(page.getByRole('heading', { name: 'Подтверждение бронирования' })).toBeVisible();
}

export async function confirmGuestBooking(page, { guestName, guestEmail }) {
	await page.getByLabel('Имя').fill(guestName);
	await page.getByLabel('Email').fill(guestEmail);
	await page.getByRole('button', { name: 'Подтвердить бронирование' }).click();

	await expect(page).toHaveURL(/\/event-types\/\d+\/book\/success\?bookingId=\d+$/);
	await expect(
		page.getByRole('heading', { name: 'Бронирование подтверждено. До встречи!' }),
	).toBeVisible();
}
