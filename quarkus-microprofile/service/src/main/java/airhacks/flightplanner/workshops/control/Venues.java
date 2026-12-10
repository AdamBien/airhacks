package airhacks.flightplanner.workshops.control;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import airhacks.flightplanner.workshops.entity.Venue;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class Venues {

    static final Comparator<Venue> BY_NAME = Comparator.comparing(Venue::name, String.CASE_INSENSITIVE_ORDER);

    Map<Long, Venue> venues = new ConcurrentHashMap<>();
    AtomicLong sequence = new AtomicLong();

    public Venue save(Venue venue) {
        if (nameExists(venue.name())) {
            throw Rejections.conflict("venue exists");
        }
        var saved = venue.withId(this.sequence.incrementAndGet());
        this.venues.put(saved.id(), saved);
        return saved;
    }

    boolean nameExists(String name) {
        return this.venues.values().stream()
                .map(Venue::name)
                .anyMatch(name::equals);
    }

    public Venue changeBuffer(long id, Duration transferBuffer) {
        var changed = this.venues.computeIfPresent(id, (_, venue) -> venue.withTransferBuffer(transferBuffer));
        if (changed == null) {
            throw Rejections.unknown("unknown venue");
        }
        return changed;
    }

    public Optional<Venue> findById(long id) {
        return Optional.ofNullable(this.venues.get(id));
    }

    public List<Venue> all() {
        return this.venues.values().stream()
                .sorted(BY_NAME)
                .toList();
    }
}
