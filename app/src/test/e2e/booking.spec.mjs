import { expect, test } from '@playwright/test';
import {
	confirmGuestBooking,
	createEventType,
	openBookingConfirmation,
	selectEventTypeInCatalog,
	selectFirstAvailableSlot,
} from './booking-flow.mjs';

test('owner creates event type and guest books first available slot', async ({ page }) => {
	const eventTypeTitle = 'Консультация Playwright';
	const eventTypeDescription = 'Проверка полного сценария бронирования';
	const guestName = 'Иван Гость';
	const guestEmail = 'guest@example.com';

	await createEventType(page, { eventTypeTitle, eventTypeDescription, durationMinutes: 30 });

	await page.getByRole('link', { name: 'Забронировать', exact: true }).click();
	await expect(page).toHaveURL(/\/event-types$/);
	await expect(page.getByRole('heading', { name: 'Выберите тип события' })).toBeVisible();

	await selectEventTypeInCatalog(page, { eventTypeTitle, durationMinutes: 30 });
	const { slotTime } = await selectFirstAvailableSlot(page, { eventTypeTitle });

	await openBookingConfirmation(page);
	await expect(page.getByRole('heading', { name: eventTypeTitle, exact: true })).toBeVisible();
	await expect(page.getByText(slotTime, { exact: true }).first()).toBeVisible();

	await confirmGuestBooking(page, { guestName, guestEmail });
	await expect(page.getByRole('heading', { name: eventTypeTitle, exact: true })).toBeVisible();
	await expect(page.getByText(slotTime, { exact: true }).first()).toBeVisible();
	await expect(page.getByRole('link', { name: 'Забронировать еще' })).toBeVisible();
});
