# Server-rendered JTE frontend without JavaScript

The frontend is rendered on the server with JTE templates and styled with Tailwind CSS; there is no SPA framework and no JavaScript for interactions. Forms are plain HTTP requests, and animations are CSS-only.

**Considered Options:** a client-side SPA (for example React) — rejected because server-rendered pages cover the booking flow and keep the stack simple.
