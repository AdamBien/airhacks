package airhacks.flightplanner.workshops.control;

import java.time.Clock;
import java.time.LocalDate;
import airhacks.flightplanner.flights.control.Flights;

public interface WorkshopsFixture {

    static Workshops workshops(Venues venues, Flights flights, LocalDate today) {
        var workshops = new Workshops();
        workshops.venues = venues;
        workshops.flights = flights;
        today(workshops, today);
        return workshops;
    }

    static void today(Workshops workshops, LocalDate today) {
        workshops.clock = Clock.fixed(today.atStartOfDay(Workshops.MUNICH).toInstant(), Workshops.MUNICH);
    }
}
