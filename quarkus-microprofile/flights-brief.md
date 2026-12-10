## Capability
- name: `flights`
- kind: new
- goal: an organizer curates the flights to and from Munich per departure airport for a workshop day
- responsibility: keep the organizer-curated flights of each workshop day and offer exactly those flights, and the departure airports they serve, to attendees

## Actors
- primary: an organizer
- supporting: workshops — capability `workshops`; the workshop a flight is curated for, its date and whether it is upcoming

## Main scenario
1. `add-flight` — the organizer adds a flight for a workshop with its departure airport, direction, flight number, airline, departure time and arrival time.
2. The system keeps the flight; the departure airport is from then on offered for that workshop.
3. `list-flights` — the organizer asks for the flights of a workshop.
4. The system returns the workshop's flights, each with departure airport, direction, flight number, airline, departure time and arrival time; by departure airport, then flights to Munich before flights from Munich, then by departure time; all of them, without a limit; when there is none, it says that no flight is curated for this workshop.

## Inputs
- flight: workshop, departure airport, direction, flight number, airline, departure time, arrival time; required: all; invalid when the departure airport is not a three-letter code or is Munich, the direction is neither to Munich nor from Munich, the flight number or the airline is empty, or the arrival time is not later than the departure time
- departure time and arrival time: each the local time at its airport, both on the workshop's date; a flight landing after midnight is invalid
- flight removal: the flight; required
- flight list request: the workshop; required

## Extensions
- 1a. the workshop does not exist -> reject it as unknown
- 1b. the workshop is not upcoming, its date is before today -> reject and say that the workshop is past
- 1c. a flight with the same flight number and direction is already curated for the workshop -> reject and say that the flight is already curated for this workshop
- 3a. the workshop does not exist -> reject it as unknown
- 3b. `remove-flight` — the organizer removes a flight (optional) -> the flight is no longer kept and no longer offered; a departure airport without any flight left is no longer offered for that workshop
- 3c. the flight to remove does not exist, or was already removed -> reject it as unknown
- 3d. the flight to remove is part of an attendee's travel plan -> remove it all the same; the travel plan ends, which is `trips`' concern
- *a. the organizer stops at any step -> nothing is pending; every request is complete by itself

## Lifecycle
- a flight is kept from the moment it is added until the organizer removes it

## Entities
- Flight

## Out of scope
- changing a flight — the organizer removes it and adds it again
- flights that land after midnight
- a kept list of departure airports — the airports offered are exactly those the organizer curated flights for
- the same connection on another date — flights are curated per workshop day, each date is a separate entry
- fares and prices — attendees compare prices with the airline or their own travel tool
- live flight data — the organizer maintains the flights
- judging whether a flight fits around the workshop — `trips` decides suitability

## Decisions
- record: a flight carries flight number and airline besides its times _(rejected: times only)_
- record: a departure airport is stated as a three-letter code _(rejected: code and name; a free name)_
- record: times are local at each airport and both on the workshop's date _(rejected: a return flight landing the next day; Munich time for both)_
- record: an arrival time not later than the departure time is rejected _(rejected: no check)_
- record: the same flight number and direction twice for one workshop is rejected _(rejected: the second entry replacing the first; keeping both)_
- record: a flight can be removed but not changed _(rejected: changing its times)_
- record: a flight that is part of a travel plan can be removed, and the travel plan ends _(rejected: rejecting the removal; the travel plan keeping the flight as it was)_
- record: flights are listed by departure airport, direction, departure time _(rejected: by direction and time; by departure time only)_

## Open issues
- how is the organizer told apart from an attendee?
