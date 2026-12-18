# H2 file database with JPA

The application stores data in an H2 file database (`./data/calendar`) accessed through Spring Data JPA, with Hibernate managing the schema. Tests use an in-memory H2 database.

**Considered Options:** PostgreSQL or another external database — rejected for the prototype because it adds infrastructure without changing the domain behavior.
