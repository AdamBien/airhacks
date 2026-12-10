## System
- name: `flightplanner`
- mission: let an airhacks workshop attendee find and keep a same-day round trip from their departure airport to a Munich workshop that runs from 10:00 to 18:00, with the way to the venue and back to the terminal accounted for
- vision: every attendee can join a Munich workshop from their home airport and sleep at home the same night

## Actors
- primary: an attendee — chooses their departure airport, sees which round trips fit around the workshop, keeps one as their travel plan and finds it again later
- primary: an organizer — keeps the workshop dates, venues and the time the way between Munich airport and the venue takes, and curates the flights that matter for each workshop day
- external: none — the system relies on no external system; flight schedules and transfer times are maintained by the organizer

## Capabilities
1. `workshops` — new — an organizer keeps each workshop's date, venue and the transfer buffer between Munich airport and the venue; the system makes a workshop day plannable. _(first: nothing else has meaning without a workshop date and venue; smallest and most stable)_
2. `flights` — new — an organizer curates the flights to and from Munich per departure airport for a workshop day; the system offers exactly those flights to attendees.
3. `trips` — new — an attendee chooses a departure airport and a workshop, sees the round trips that fit around it, and keeps one as their travel plan; the system tells them when no round trip fits.

## Interactions
- `flights` relies on `workshops` for the workshop days flights are curated for
- `trips` relies on `workshops` for the workshop's date, venue and transfer buffer
- `trips` relies on `flights` for the flights available from the chosen departure airport on the workshop day

## Language
- Workshop — one airhacks workshop day in Munich, 10:00 to 18:00, at one venue; owned by `workshops`
- Venue — the place in Munich where a workshop takes place; owned by `workshops`
- Transfer buffer — the time the organizer states for getting from Munich airport to the venue, and from the venue back to the departure terminal including check-in; owned by `workshops`
- Departure airport — the airport an attendee leaves from in the morning and returns to in the evening; owned by `flights`
- Flight — one organizer-curated connection between a departure airport and Munich, in either direction, on a workshop day; owned by `flights`
- Round trip — an outbound and a return flight for the same workshop day and departure airport; owned by `trips`
- Suitable — a round trip whose arrival plus transfer buffer is before the workshop starts and whose return departure minus transfer buffer is after it ends; owned by `trips`
- Travel plan — the suitable round trip an attendee keeps for one workshop; owned by `trips`

## Invariants
- a round trip is suitable only when the attendee reaches the venue before 10:00 and reaches the departure terminal in time for the return flight after 18:00, using the organizer's transfer buffer for that venue
- every flight the system knows either lands in or leaves from Munich on a workshop day
- a travel plan refers to one workshop and one round trip of that workshop's day and departure airport
- a travel plan belongs to the attendee who kept it; the organizer never sees it

## Success measures
- the share of attendees who attend a workshop without an overnight stay
- the share of attendees who keep a travel plan in the system before the workshop

## Out of scope
- booking and payment — the system never books or pays for a flight
- fares and prices — the system shows times only
- overnight stays and hotels — only same-day round trips; no multi-day planning
- destinations other than Munich — the venue is always in Munich
- live flight or travel-time data — the organizer maintains both
- alternatives when nothing fits — the system says so; the attendee picks another airport themselves

## Decisions
- record: three capabilities `workshops`, `flights`, `trips` _(rejected: one `catalog` for workshops and flights — flights change far more often than workshop dates; flights inside `workshops`; a separate suitability capability — no actor asks for it by itself)_
- record: the organizer curates the flights _(rejected: an external flight data provider; the attendee entering flights)_
- record: the transfer buffer is a fixed value the organizer sets per venue _(rejected: the attendee choosing a transport mode; a live travel-time service)_
- record: selecting a round trip keeps it as a travel plan, nothing more _(rejected: handing off to a booking site; booking on the attendee's behalf; showing details only)_
- record: when no round trip fits, the system only says so _(rejected: suggesting nearby airports; showing the closest misses)_
- record: travel plans are private to the attendee _(rejected: the organizer seeing arrivals and departures or a head count)_
- record: `workshops` is built first _(rejected: `flights` first to prove the data; `trips` first for visible value)_

## Open issues
- where does the system learn who an attendee is: its own sign-up, or the existing workshop registration? The answer may add an external system.
- does the transfer buffer differ between morning (airport to venue) and evening (venue to terminal, with check-in and security)? Decided inside `workshops`, but it changes the invariant's wording.

---

## Hand-off, in build order

```
/capability-brief "workshops — new — an organizer keeps each workshop's date, venue and the transfer buffer between Munich airport and the venue; the system makes a workshop day plannable"
/capability-brief "flights — new — an organizer curates the flights to and from Munich per departure airport for a workshop day; the system offers exactly those flights to attendees"
/capability-brief "trips — new — an attendee chooses a departure airport and a workshop, sees the round trips that fit around it, and keeps one as their travel plan; the system tells them when no round trip fits"
/sbce new
```

Read and sign off the brief between the capability briefs and `/sbce new`; that pause is where the carving is confirmed before it becomes packages.

## Notes for `/capability-brief workshops`
- Workshop hours are fixed at 10:00 to 18:00; whether the organizer can change them per workshop was not asked.
- The transfer buffer may need two values, one per direction. See the open issue.

## Notes for `/capability-brief flights`
- The departure airports offered to attendees are exactly those the organizer curated flights for.
- Flights are curated per workshop day, so the same connection on another date is a separate entry.

## Notes for `/capability-brief trips`
- The attendee is identified and returns to their plan later. How they are identified depends on the open registration issue.
- "No fit" is a plain statement, with no suggestions.
