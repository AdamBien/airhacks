package airhacks.flightplanner.flights.control;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import airhacks.flightplanner.flights.entity.Flight;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class Flights {

    Map<Long, Flight> flights = new ConcurrentHashMap<>();
    AtomicLong sequence = new AtomicLong();

    public Flight save(Flight flight) {
        var saved = flight.withId(this.sequence.incrementAndGet());
        this.flights.put(saved.id(), saved);
        return saved;
    }

    public boolean curatedFor(long workshopId) {
        return this.flights.values().stream()
                .anyMatch(flight -> flight.isFor(workshopId));
    }
}
