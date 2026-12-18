import { expect, test } from '@playwright/test';

test('owner creates event type and guest books first available slot', async ({ page }) => {
	const eventTitle = 'Консультация Playwright';
	const eventDescription = 'Проверка полного сценария бронирования';
	const guestName = 'Иван Гость';
	const guestEmail = 'guest@example.com';

	await page.goto('/owner');
	await expect(page.getByRole('heading', { name: 'Кабинет владельца календаря' })).toBeVisible();
	await expect(page.getByRole('heading', { name: 'Новый тип события' })).toBeVisible();

	await page.getByLabel('Название').fill(eventTitle);
	await page.getByLabel('Описание').fill(eventDescription);
	await page.getByLabel('Длительность, минут').fill('30');
	await page.getByRole('button', { name: 'Создать тип события' }).click();

	await expect(page).toHaveURL(/\/owner$/);
	await expect(page.getByRole('alert')).toContainText('Тип события создан');
	await expect(page.locator('tr', { hasText: eventTitle })).toContainText('30 мин');

	await page.getByRole('link', { name: 'Забронировать', exact: true }).click();
	await expect(page).toHaveURL(/\/event-types$/);
	await expect(page.getByRole('heading', { name: 'Выберите тип события' })).toBeVisible();

	const catalogCard = page.locator('a[href^="/event-types/"]', { hasText: eventTitle });
	await expect(catalogCard).toContainText('30 мин');
	await catalogCard.click();

	await expect(page.getByRole('heading', { name: eventTitle, exact: true })).toBeVisible();
	await expect(page.getByRole('heading', { name: 'Календарь' })).toBeVisible();
	await expect(page.getByText('Выберите дату в календаре.')).toBeVisible();

	const calendarSection = page.locator('section', {
		has: page.getByRole('heading', { name: 'Календарь' }),
	});
	const firstDateLink = calendarSection.locator('a[href*="date="]').first();
	await expect(firstDateLink).toBeVisible();
	await firstDateLink.click();

	const slotsSection = page.locator('aside', {
		has: page.getByRole('heading', { name: 'Статус слотов' }),
	});
	const firstFreeSlot = slotsSection.locator('a[href*="start="]').first();
	await expect(firstFreeSlot).toContainText('Свободно');
	const slotTime = (await firstFreeSlot.locator('span').first().innerText()).trim();
	await firstFreeSlot.click();

	const continueLink = page.getByRole('link', { name: 'Продолжить' });
	await expect(continueLink).toHaveAttribute('href', /\/book\?start=/);
	await continueLink.click();

	await expect(page.getByRole('heading', { name: 'Подтверждение бронирования' })).toBeVisible();
	await expect(page.getByRole('heading', { name: eventTitle, exact: true })).toBeVisible();
	await expect(page.getByText(slotTime, { exact: true }).first()).toBeVisible();

	await page.getByLabel('Имя').fill(guestName);
	await page.getByLabel('Email').fill(guestEmail);
	await page.getByRole('button', { name: 'Подтвердить бронирование' }).click();

	await expect(page).toHaveURL(/\/event-types\/\d+\/book\/success\?bookingId=\d+$/);
	await expect(
		page.getByRole('heading', { name: 'Бронирование подтверждено. До встречи!' }),
	).toBeVisible();
	await expect(page.getByRole('heading', { name: eventTitle, exact: true })).toBeVisible();
	await expect(page.getByText(slotTime, { exact: true }).first()).toBeVisible();
	await expect(page.getByRole('link', { name: 'Забронировать еще' })).toBeVisible();
});
