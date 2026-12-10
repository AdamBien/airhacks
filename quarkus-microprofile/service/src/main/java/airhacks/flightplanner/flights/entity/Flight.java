package airhacks.flightplanner.flights.entity;

public record Flight(long id, long workshopId) {

    public static Flight of(long workshopId) {
        return new Flight(0, workshopId);
    }

    public Flight withId(long id) {
        return new Flight(id, this.workshopId);
    }

    public boolean isFor(long workshopId) {
        return this.workshopId == workshopId;
    }
}
