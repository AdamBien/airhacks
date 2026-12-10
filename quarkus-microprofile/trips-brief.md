## Capability
- name: `trips`
- kind: new
- goal: an attendee gets the round trips from their departure airport that fit around a workshop and keeps one as their travel plan
- responsibility: show an attendee the suitable round trips for a workshop and a departure airport, keep the one they choose as their private travel plan, and say so when no round trip fits

## Actors
- primary: an attendee
- supporting: workshops — capability `workshops`; the workshop's date, start, end, venue and transfer buffer, and whether it is upcoming
- supporting: flights — capability `flights`; the departure airports offered for a workshop and the flights from and to each

## Main scenario
1. `list-airports` — the attendee asks for the departure airports of a workshop.
2. The system returns the departure airports offered for that workshop, by code, alphabetically.
3. `find-roundtrips` — the attendee asks for the round trips for a workshop and one of its departure airports.
4. The system returns the suitable round trips, each with its outbound and its return flight: flight number, airline, departure time and arrival time; the latest outbound departure first, among equal outbound flights the earliest return departure first; all of them, without a limit; when none is suitable, it says that no round trip fits, without suggestions.
5. `keep-plan` — the attendee keeps one of the round trips for the workshop.
6. The system keeps it as the attendee's travel plan for that workshop.
7. `show-plan` — the attendee asks for their travel plan for a workshop.
8. The system returns the travel plan: the workshop's date and venue and the outbound and return flight, each with flight number, airline, departure time and arrival time; when none is kept, it says that no travel plan is kept.

## Inputs
- airport request: the workshop; required
- round trip request: workshop, departure airport; required: both; invalid when the departure airport is not a three-letter code
- round trip to keep: workshop, outbound flight, return flight; required: all
- plan request: the workshop; required
- plan to discard: the workshop; required

## Extensions
- 1a. the workshop does not exist -> reject it as unknown
- 1b. the workshop is not upcoming, its date is before today -> reject and say that the workshop is past
- 3a. the workshop does not exist -> reject it as unknown
- 3b. the workshop is not upcoming -> reject and say that the workshop is past
- 3c. the departure airport is not offered for the workshop -> reject it as not offered for this workshop
- 4a. a round trip whose outbound arrival plus transfer buffer is exactly the workshop's start, or whose return departure minus transfer buffer is exactly its end -> it is suitable
- 5a. the workshop, or one of the two flights, does not exist or is no longer offered -> reject and say so
- 5b. the workshop is not upcoming -> reject and say that the workshop is past
- 5c. the round trip is not suitable -> reject and say that it does not fit around the workshop
- 5d. the attendee already has a travel plan for the workshop -> the round trip replaces it; there is one travel plan per attendee and workshop
- 5e. the same round trip is kept again -> the travel plan stays as it is
- 7a. a flight of the travel plan was removed by the organizer -> no travel plan is returned; the system says that the flight is no longer offered
- 7b. the venue's transfer buffer changed and the kept round trip is no longer suitable -> return the travel plan marked as no longer suitable
- 7c. `discard-plan` — the attendee discards their travel plan for a workshop (optional) -> the travel plan is no longer kept
- 7d. there is no travel plan to discard -> say that no travel plan is kept
- *a. anyone other than the attendee who kept it asks for a travel plan -> it is never shown; the organizer sees no travel plan, not even a count
- *b. the attendee stops before keeping a round trip -> nothing is kept

## Lifecycle
- one travel plan per attendee and workshop; it starts when the attendee keeps a round trip, is replaced when they keep another one, and ends when they discard it, when the organizer removes one of its flights, or on the day after the workshop

## Entities
- TravelPlan

## Out of scope
- suggestions when nothing fits: nearby airports, closest misses — the system only says so; the attendee picks another airport themselves
- one list of an attendee's travel plans across workshops — plans are seen per workshop
- several travel plans for one workshop
- booking, payment, fares and prices — attendees book with the airline or their own travel tool
- overnight stays — only same-day round trips
- the organizer seeing travel plans or their number — travel plans are private to the attendee

## Decisions
- record: a round trip that reaches the venue exactly at the start, or leaves exactly a transfer buffer after the end, is suitable _(rejected: strictly before and strictly after)_
- record: round trips are shown latest outbound first, then earliest return _(rejected: earliest outbound first; shortest day first)_
- record: keeping another round trip replaces the travel plan _(rejected: rejecting it until the plan is discarded; several plans per workshop)_
- record: the attendee can discard a travel plan _(rejected: no discarding; one list of all their plans)_
- record: a travel plan made unsuitable by a changed transfer buffer is shown with a warning _(rejected: ending the plan; showing it unchanged)_
- record: a travel plan ends on the day after the workshop _(rejected: keeping plans of past workshops)_
- record: only the departure airports offered for the workshop can be chosen _(rejected: any three-letter code answered with "no round trip fits"; no offered list)_
- record: a travel plan whose flight was removed ends, and the attendee is told the flight is no longer offered _(rejected: rejecting the removal; the plan keeping the flight as it was)_

## Open issues
- where does the system learn who an attendee is: its own sign-up, or the existing workshop registration? The answer may add an external system.
- where does the attendee see the workshops to choose from?
- what does the system say when no departure airport is offered for a workshop?
