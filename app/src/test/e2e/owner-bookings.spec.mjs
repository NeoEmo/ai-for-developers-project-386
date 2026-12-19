import { expect, test } from '@playwright/test';
import {
	confirmGuestBooking,
	createEventType,
	openBookingConfirmation,
	selectEventTypeInCatalog,
	selectFirstAvailableSlot,
} from './booking-flow.mjs';

test('owner sees new guest booking in upcoming bookings list', async ({ page }) => {
	const uniqueSuffix = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
	const eventTypeTitle = `Консультация Owner ${uniqueSuffix}`;
	const eventTypeDescription = 'Проверка отображения бронирования у владельца';
	const guestName = `Гость ${uniqueSuffix}`;
	const guestEmail = `guest-${uniqueSuffix}@example.com`;

	await createEventType(page, { eventTypeTitle, eventTypeDescription, durationMinutes: 30 });

	await page.goto('/event-types');
	await selectEventTypeInCatalog(page, { eventTypeTitle, durationMinutes: 30 });
	const { selectedDate, slotTime } = await selectFirstAvailableSlot(page, { eventTypeTitle });

	await openBookingConfirmation(page);
	await confirmGuestBooking(page, { guestName, guestEmail });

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
	await expect(bookingRow).toContainText(eventTypeTitle);
	await expect(bookingRow).toContainText(guestName);
	await expect(bookingRow).toContainText(guestEmail);
	await expect(bookingRow).toContainText(expectedSlotLabel);
});
