package airhacks.flightplanner.workshops.control;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import airhacks.flightplanner.flights.control.Flights;
import airhacks.flightplanner.workshops.entity.Venue;
import airhacks.flightplanner.workshops.entity.Workshop;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class Workshops {

    static final ZoneId MUNICH = ZoneId.of("Europe/Berlin");

    Map<Long, Workshop> workshops = new ConcurrentHashMap<>();
    AtomicLong sequence = new AtomicLong();
    Clock clock = Clock.system(MUNICH);

    @Inject
    Venues venues;

    @Inject
    Flights flights;

    public LocalDate today() {
        return LocalDate.now(this.clock);
    }

    public Workshop save(Workshop workshop) {
        if (this.venues.findById(workshop.venueId()).isEmpty()) {
            throw Rejections.conflict("unknown venue");
        }
        if (dateTaken(workshop.date())) {
            throw Rejections.conflict("date is taken");
        }
        var saved = workshop.withId(this.sequence.incrementAndGet());
        this.workshops.put(saved.id(), saved);
        return saved;
    }

    boolean dateTaken(LocalDate date) {
        return this.workshops.values().stream()
                .anyMatch(workshop -> workshop.isOn(date));
    }

    public void remove(long id) {
        if (!this.workshops.containsKey(id)) {
            throw Rejections.unknown("unknown workshop");
        }
        if (this.flights.curatedFor(id)) {
            throw Rejections.conflict("flights exist");
        }
        this.workshops.remove(id);
    }

    public List<Workshop> upcoming() {
        var today = today();
        return this.workshops.values().stream()
                .filter(workshop -> workshop.isUpcoming(today))
                .sorted(Comparator.comparing(Workshop::date))
                .toList();
    }

    public Venue venueOf(Workshop workshop) {
        return this.venues.findById(workshop.venueId()).orElseThrow();
    }
}
