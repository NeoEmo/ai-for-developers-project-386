# Atomic booking with an in-JVM lock

Concurrent booking requests are serialized in a single JVM with a `ReentrantLock` around a transaction, so an overlap check and insert are atomic within one application instance. This avoids database-specific range locking and custom constraints while guaranteeing that only one competing request succeeds; the others get a conflict response.

**Considered Options:** enforcing intersections with database constraints or locks — deferred because overlaps are over arbitrary intervals, not just equal start times, and the prototype uses H2.

**Consequences:** the guarantee holds only for one application instance; running several instances would require a database-level coordination mechanism.
