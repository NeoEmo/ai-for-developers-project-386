# Calendar Booking

A single-owner calendar booking service where the **Owner** publishes **EventTypes** and a **Guest** books a **Slot** without an account.

## Language

### Participants

**Owner** ("владелец календаря"):
The single predefined person who owns the calendar, creates **EventTypes**, and sees upcoming **Bookings**.
_Avoid_: User, admin, host

**Guest** ("гость"):
A person who books a **Slot** of an **EventType** without an account.
_Avoid_: Client, customer, user

### Booking model

**EventType** ("тип события"):
A template for a meeting with a title, description, and duration that the **Owner** creates.
_Avoid_: Event, meeting type, service

**Slot** ("слот"):
A time interval of an **EventType**'s duration that a **Guest** can book when it is free and follows the **Schedule**.
_Avoid_: Time slot, cell, window

**Booking** ("бронирование"):
A **Guest**'s reservation of a specific **Slot** of an **EventType**.
_Avoid_: Appointment, reservation, order

**Conflict** ("конфликт"):
A booking attempt whose interval overlaps an existing **Booking**; intervals that only touch do not conflict.
_Avoid_: Collision, double booking

**Availability** ("доступность"):
The free **Slots** of an **EventType** across the **Booking window**.
_Avoid_: Schedule, calendar

### Scheduling

**Schedule** ("расписание"):
The **Owner**'s fixed availability rules: timezone Europe/Moscow, Monday to Friday 09:00-18:00, a 30-minute step between **Slot** starts, and durations from 30 to 240 minutes in 30-minute increments.
_Avoid_: Working hours, calendar settings

**Booking window** ("окно записи"):
The 14 calendar days starting tomorrow in the **Owner**'s timezone during which a **Guest** can book **Slots**.
_Avoid_: Horizon, range, period

### Pages

**Main page** ("главная страница"):
The landing page that introduces the service and leads to the booking flow.
_Avoid_: Home page, index page, landing page
