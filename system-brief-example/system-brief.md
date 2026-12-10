## System
- name: `conference`
- mission: bring a conference's talks from proposal to a seated audience, for speakers, organizers and attendees
- vision: developers starting a new system take this one as the reference for how to structure it

## Actors
- primary: a speaker — gets a talk proposal decided
- primary: an organizer — decides proposals and turns the accepted talks into a schedule
- primary: an attendee — secures a place at the conference and a seat in the sessions they want
- external: none — the system is self-contained

## Capabilities
1. `proposals` — new — a speaker gets a talk proposal decided; the system has it decided by an organizer and keeps the outcome. _(first: nothing can be scheduled or attended before talks exist, and it stands alone)_
2. `schedule` — new — an organizer gets a conference schedule; the system keeps every accepted talk placed as a session in a room and time slot.
3. `registration` — new — an attendee secures a place at the conference; the system keeps who attends.
4. `reservations` — new — an attendee secures a seat in a session; the system keeps who sits where.

## Interactions
- `schedule` relies on `proposals` for the accepted talks
- `reservations` relies on `schedule` for the sessions a seat can be held in

## Language
- Proposal — a talk a speaker offers to the conference, awaiting or carrying an organizer's decision; owned by `proposals`
- Talk — the content of an accepted proposal; owned by `proposals`
- Session — a talk placed in a room and time slot; owned by `schedule`
- Place — an attendee's admission to the conference as a whole; owned by `registration`
- Seat — an attendee's spot in one session; owned by `reservations`

## Invariants
- only a proposal an organizer accepted is ever placed on the schedule

## Success measures
- someone who has never seen the application names its four responsibilities from its structure alone

## Out of scope
- sponsors — adds size without showing anything about structure the four capabilities do not already show
- travel and lodging — same reason
- recordings — same reason
- session feedback — same reason
- conference fees and payment — registration is free; the system is self-contained

## Decisions
- record: the domain is a conference _(rejected: workshop booking, lending library, shop orders)_
- record: four capabilities, with `registration` and `reservations` apart _(rejected: three capabilities with session picking inside registration, which gives one capability two outcomes; two capabilities `program` and `registration`, which leaves fewer boundaries to show)_
- record: the system relies on no external system _(rejected: a payment provider, mail delivery, an identity provider)_
- record: registration is free _(rejected: a fee recorded by the system but collected outside it)_

## Open issues
- may an attendee without a place at the conference hold a seat in a session? If not, `reservations` also relies on `registration`.
- may the seats held in a session exceed the capacity of its room?
- what happens to the seats held in a session when the session is moved or cancelled?
- stack not declared

## Hand-off

Run in build order, then read and sign off the brief before `/sbce new`:

1. `/capability-brief "proposals — a speaker gets a talk proposal decided; the system has it decided by an organizer and keeps the outcome"`
2. `/capability-brief "schedule — an organizer gets a conference schedule; the system keeps every accepted talk placed as a session in a room and time slot"`
3. `/capability-brief "registration — an attendee secures a place at the conference; the system keeps who attends"`
4. `/capability-brief "reservations — an attendee secures a seat in a session; the system keeps who sits where"`
5. `/sbce new`

## Notes carried forward (not part of the brief)

- for `/sbce new`: the original request named `/microprofile-server` as the stack; nothing in the repository declares it, so `/sbce new` will ask.
- for `/capability-brief reservations`: the first three open issues land here; the room-capacity and registered-attendee rules were offered as system-wide rules and not selected.
- for `/capability-brief registration`: no fee, no payment.
