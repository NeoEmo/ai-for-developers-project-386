# Single predefined owner without authentication

The prototype has one predefined **Owner** and no authentication: **Owner** is a fixed concept in the domain, `/owner` is publicly accessible, and there is no sign-in flow. This keeps the scope focused on scheduling and booking rules instead of account management. Browser POST forms keep CSRF protection, while `/api/**` is exempt because it does not use cookie authentication.

**Refactoring candidate:** this is a current-step implementation detail; if later steps introduce accounts, multiple **Owners**, or access control, revisit this decision.
