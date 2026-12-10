## Capability
- name: `workshops`
- kind: new
- goal: an organizer keeps each workshop's date, venue and the transfer buffer between Munich airport and the venue
- responsibility: keep the venues with their transfer buffer and the workshops taking place at them, so that a workshop day is plannable

## Actors
- primary: an organizer
- supporting: flights — capability `flights`; whether flights are curated for a workshop

## Main scenario
1. `add-venue` — the organizer adds a venue with its name and transfer buffer.
2. The system keeps the venue.
3. `list-venues` — the organizer asks for the venues.
4. The system returns all venues, each with name and transfer buffer.
5. `add-workshop` — the organizer adds a workshop with its date, its venue and, when it differs from 18:00, its end.
6. The system keeps the workshop, starting at 10:00 and ending at 18:00 when no end is stated.
7. `list-workshops` — the organizer asks for the workshops.
8. The system returns the upcoming workshops, those dated today or later, each with date, end, venue and transfer buffer; earliest first; all of them, without a limit; when there is none, it says that no workshop is planned.

## Inputs
- venue: name, transfer buffer; required: both; invalid when the name is empty or the transfer buffer is not a whole number of minutes above 0
- transfer buffer change: venue, transfer buffer; required: both; invalid when the transfer buffer is not a whole number of minutes above 0
- workshop: date, venue, end; required: date and venue; invalid when the date is today or earlier, or the end is neither 18:00 nor 20:00
- workshop removal: the workshop; required

## Extensions
- 1a. a venue with the same name exists -> reject and say that the venue exists
- 1b. `change-buffer` — the organizer changes the transfer buffer of a venue (optional) -> the new transfer buffer applies to all workshops at that venue from then on
- 1c. the venue of a transfer buffer change does not exist -> reject it as unknown
- 5a. a workshop exists on the same date -> reject and say that the date is taken
- 5b. the venue does not exist -> reject it as unknown
- 7a. `remove-workshop` — the organizer removes a workshop (optional) -> the workshop is no longer kept
- 7b. the workshop to remove does not exist, or was already removed -> reject it as unknown
- 7c. flights are curated for the workshop to remove -> reject and say that flights exist; the organizer removes the flights first
- *a. the organizer stops at any step -> nothing is pending; every request is complete by itself

## Lifecycle
- a venue is kept from the moment it is added; it is never removed
- a workshop is kept from the moment it is added until the organizer removes it; from the day after its date it is no longer listed

## Entities
- Venue, Workshop

## Out of scope
- changing a workshop — the organizer removes it and adds it again
- removing or renaming a venue — only its transfer buffer changes
- a start other than 10:00 and an end other than 18:00 or 20:00
- two workshops on one date
- a separate transfer buffer for the morning and the evening — one value serves both directions
- venues outside Munich — the venue is always in Munich

## Decisions
- record: a venue is kept once with its transfer buffer and reused by workshops _(rejected: venue and transfer buffer stated anew with each workshop)_
- record: the transfer buffer is one value for both directions _(rejected: a morning and an evening value)_
- record: a workshop ends at 18:00 or 20:00, 18:00 when none is stated _(rejected: any end after 10:00; an end that must always be stated)_
- record: one workshop per date _(rejected: several at different venues; no limit)_
- record: only future dates are accepted _(rejected: today or later; any date)_
- record: a workshop with curated flights cannot be removed _(rejected: removing its flights and travel plans with it)_
- record: a workshop can be removed but not changed _(rejected: changing date, venue, end or transfer buffer of a workshop)_
- record: a venue's transfer buffer can be changed, the venue cannot be removed _(rejected: removing an unused venue; a venue that never changes)_
- record: venue names are unique _(rejected: two venues with the same name)_
- record: the list shows upcoming workshops, earliest first _(rejected: all workshops including past ones, earliest or latest first)_

## Open issues
- how is the organizer told apart from an attendee?
- in which order are the venues listed, and what does the system say when there is none?
