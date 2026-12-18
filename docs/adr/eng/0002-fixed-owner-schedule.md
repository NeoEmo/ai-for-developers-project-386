# Fixed owner schedule

Instead of configurable availability like Cal.com, the prototype uses a fixed **Schedule** configured in `app.schedule`: timezone Europe/Moscow, Monday to Friday 09:00-18:00, a 30-minute step, a 14-day **Booking window** starting tomorrow, and **EventType** durations from 30 to 240 minutes in 30-minute increments. Fixed rules make **Slot** generation deterministic and easy to test while the booking flow is the focus.

**Considered Options:** configurable availability per day with buffers and limits, as in Cal.com — deferred because it adds a large configuration surface not required by the current step.

**Refactoring candidate:** this is a current-step implementation detail; if later steps need configurable availability, revisit this decision.
