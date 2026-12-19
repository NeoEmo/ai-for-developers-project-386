import { expect, test } from '@playwright/test';

test('owner sees new guest booking in upcoming bookings list', async ({ page }) => {
	const uniqueSuffix = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
	const eventTitle = `Консультация Owner ${uniqueSuffix}`;
	const eventDescription = 'Проверка отображения бронирования у владельца';
	const guestName = `Гость ${uniqueSuffix}`;
	const guestEmail = `guest-${uniqueSuffix}@example.com`;

	await page.goto('/owner');
	await expect(page.getByRole('heading', { name: 'Кабинет владельца календаря' })).toBeVisible();

	await page.getByLabel('Название').fill(eventTitle);
	await page.getByLabel('Описание').fill(eventDescription);
	await page.getByLabel('Длительность, минут').fill('30');
	await page.getByRole('button', { name: 'Создать тип события' }).click();

	await expect(page).toHaveURL(/\/owner$/);
	await expect(page.getByRole('alert')).toContainText('Тип события создан');
	await expect(page.locator('tr', { hasText: eventTitle })).toContainText('30 мин');

	const catalogCard = page.locator('a[href^="/event-types/"]', { hasText: eventTitle });
	await page.goto('/event-types');
	await expect(catalogCard).toContainText('30 мин');
	await catalogCard.click();

	await expect(page.getByRole('heading', { name: eventTitle, exact: true })).toBeVisible();
	const calendarSection = page.locator('section', {
		has: page.getByRole('heading', { name: 'Календарь' }),
	});
	const firstDateLink = calendarSection.locator('a[href*="date="]').first();
	await expect(firstDateLink).toBeVisible();
	const dateHref = await firstDateLink.getAttribute('href');
	const selectedDate = new URL(dateHref, 'http://localhost').searchParams.get('date');
	expect(selectedDate).toMatch(/^\d{4}-\d{2}-\d{2}$/);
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
	await page.getByLabel('Имя').fill(guestName);
	await page.getByLabel('Email').fill(guestEmail);
	await page.getByRole('button', { name: 'Подтвердить бронирование' }).click();

	await expect(page).toHaveURL(/\/event-types\/\d+\/book\/success\?bookingId=\d+$/);
	await expect(
		page.getByRole('heading', { name: 'Бронирование подтверждено. До встречи!' }),
	).toBeVisible();

	const [year, month, day] = selectedDate.split('-');
	const expectedSlotLabel = `${day}.${month}.${year}, ${slotTime}`;

	await page.goto('/owner');
	await expect(page.getByRole('heading', { name: 'Кабинет владельца календаря' })).toBeVisible();
	const upcomingSection = page.locator('section', {
		has: page.getByRole('heading', { name: 'Предстоящие бронирования' }),
	});
	await expect(upcomingSection.getByRole('heading', { name: 'Предстоящие бронирования' })).toBeVisible();
	const bookingRow = upcomingSection.locator('tr', { hasText: guestEmail });
	await expect(bookingRow).toHaveCount(1);
	await expect(bookingRow).toBeVisible();
	await expect(bookingRow).toContainText(eventTitle);
	await expect(bookingRow).toContainText(guestName);
	await expect(bookingRow).toContainText(guestEmail);
	await expect(bookingRow).toContainText(expectedSlotLabel);
});
