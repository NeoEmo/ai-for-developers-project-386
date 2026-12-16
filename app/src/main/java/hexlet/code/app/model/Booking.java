package hexlet.code.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "bookings",
        indexes = {
                @Index(name = "idx_bookings_start_at", columnList = "start_at"),
                @Index(name = "idx_bookings_end_at", columnList = "end_at")
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_type_id", nullable = false)
    private EventType eventType;

    @Column(name = "start_at", nullable = false)
    private Instant startAt;

    @Column(name = "end_at", nullable = false)
    private Instant endAt;

    @Column(name = "guest_name", nullable = false, length = 200)
    private String guestName;

    @Column(name = "guest_email", nullable = false, length = 254)
    private String guestEmail;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Booking(EventType eventType, Instant startAt, Instant endAt, String guestName, String guestEmail,
            Instant createdAt) {
        this.eventType = eventType;
        this.startAt = startAt;
        this.endAt = endAt;
        this.guestName = guestName;
        this.guestEmail = guestEmail;
        this.createdAt = createdAt;
    }
}
