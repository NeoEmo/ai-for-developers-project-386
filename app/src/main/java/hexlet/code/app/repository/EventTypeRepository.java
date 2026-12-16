package hexlet.code.app.repository;

import hexlet.code.app.model.EventType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventTypeRepository extends JpaRepository<EventType, Long> {

    List<EventType> findAllByOrderByIdAsc();
}
