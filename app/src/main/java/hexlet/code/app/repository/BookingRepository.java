package hexlet.code.app.repository;

import hexlet.code.app.model.Booking;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByStartAtLessThanAndEndAtGreaterThan(Instant endExclusive, Instant startExclusive);

    List<Booking> findByEndAtGreaterThanAndStartAtLessThanOrderByStartAtAsc(
            Instant windowStart,
            Instant windowEnd
    );

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.eventType
            WHERE b.startAt >= :now
            ORDER BY b.startAt ASC, b.id ASC
            """)
    List<Booking> findUpcoming(@Param("now") Instant now);
}
