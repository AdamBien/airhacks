/// # Workshops
/// > Keep the venues with their transfer buffer and the workshops at them, so that a workshop day is plannable.
///
/// ## Boundary
/// - `add-venue` — keep a venue with its name and its transfer buffer
/// - `change-buffer` — change the transfer buffer of a venue
/// - `list-venues` — return the venues
/// - `add-workshop` — keep a workshop with its date, its venue and its end
/// - `remove-workshop` — remove a workshop
/// - `list-workshops` — return the upcoming workshops
///
/// ## Requirements
/// ### R1: Add a venue
/// - R1.1 — When an organizer adds a venue with a name and a transfer buffer, the BC shall keep the venue.
/// - R1.2 — If the name is empty, then the BC shall reject the venue and name the name as invalid.
/// - R1.3 — If the transfer buffer is not a whole number of minutes above 0, then the BC shall reject the venue and name the transfer buffer as invalid.
/// - R1.4 — If the name and the transfer buffer are both invalid, then the BC shall name both in the rejection.
/// - R1.5 — If a venue with the same name exists, then the BC shall reject the venue and say that the venue exists.
///
/// ### R2: Change the transfer buffer
/// - R2.1 — When an organizer changes the transfer buffer of a venue, the BC shall apply the new transfer buffer to all workshops at that venue.
/// - R2.2 — If the new transfer buffer is not a whole number of minutes above 0, then the BC shall reject the change and name the transfer buffer as invalid.
/// - R2.3 — If the venue does not exist, then the BC shall reject the change and report the venue as unknown.
///
/// ### R3: List the venues
/// - R3.1 — When an organizer asks for the venues, the BC shall return all venues, each with its name and its transfer buffer.
/// - R3.2 — The BC shall order the venues by name, alphabetically.
/// - R3.3 — If no venue is kept, then the BC shall say that no venue is kept.
///
/// ### R4: Add a workshop
/// - R4.1 — When an organizer adds a workshop with a date and a venue, the BC shall keep the workshop with a start of 10:00.
/// - R4.2 — When an organizer adds a workshop without an end, the BC shall keep the workshop with an end of 18:00.
/// - R4.3 — When an organizer adds a workshop with an end of 18:00 or 20:00, the BC shall keep the workshop with that end.
/// - R4.4 — If the date is today or earlier, then the BC shall reject the workshop and name the date as invalid.
/// - R4.5 — If the end is neither 18:00 nor 20:00, then the BC shall reject the workshop and name the end as invalid.
/// - R4.6 — If the date or the venue is missing, then the BC shall reject the workshop and name the missing part.
/// - R4.7 — If more than one part is invalid or missing, then the BC shall name every such part in the rejection.
/// - R4.8 — If the venue does not exist, then the BC shall reject the workshop and report the venue as unknown.
/// - R4.9 — If a workshop exists on the same date, then the BC shall reject the workshop and say that the date is taken.
///
/// ### R5: Remove a workshop
/// - R5.1 — While no flight is curated for a workshop, when an organizer removes the workshop, the BC shall no longer keep it.
/// - R5.2 — If flights are curated for the workshop, then the BC shall reject the removal and say that flights exist.
/// - R5.3 — If the workshop does not exist, then the BC shall reject the removal and report the workshop as unknown.
///
/// ### R6: List the workshops
/// - R6.1 — When an organizer asks for the workshops, the BC shall return every workshop dated today or later, each with date, end, venue and transfer buffer.
/// - R6.2 — The BC shall order the returned workshops by date, earliest first.
/// - R6.3 — The BC shall not return a workshop dated before today.
/// - R6.4 — If no workshop is dated today or later, then the BC shall say that no workshop is planned.
///
/// ## Entities
/// - Venue, Workshop
///
/// ## Decisions
/// - D1 — A venue is kept once with its transfer buffer and reused by workshops. _(rejected: venue and transfer buffer stated anew with each workshop)_
/// - D2 — The transfer buffer is one value for both directions. _(rejected: a morning and an evening value)_
/// - D3 — A workshop ends at 18:00 or 20:00, 18:00 when none is stated. _(rejected: any end after 10:00; an end that must always be stated)_
/// - D4 — One workshop per date. _(rejected: several at different venues; no limit)_
/// - D5 — Only future dates are accepted. _(rejected: today or later; any date)_
/// - D6 — A workshop with curated flights cannot be removed. _(rejected: removing its flights and travel plans with it)_
/// - D7 — A workshop can be removed but not changed. _(rejected: changing date, venue, end or transfer buffer of a workshop)_
/// - D8 — The transfer buffer of a venue can be changed, the venue cannot be removed. _(rejected: removing an unused venue; a venue that never changes)_
/// - D9 — Venue names are unique. _(rejected: two venues with the same name)_
/// - D10 — The list shows upcoming workshops, earliest first. _(rejected: all workshops including past ones, earliest or latest first)_
/// - D11 — The BC does not check who calls it; whoever reaches it is the organizer. _(why: how an attendee is identified is still open; rejected: rejecting everyone who is not the organizer)_
/// - D12 — Venues are listed by name. _(rejected: newest first)_
///
/// ## Out of scope
/// - telling the organizer apart from an attendee
/// - changing a workshop; the organizer removes it and adds it again
/// - removing or renaming a venue
/// - a start other than 10:00 and an end other than 18:00 or 20:00
/// - two workshops on one date
/// - a separate transfer buffer for the morning and the evening
/// - venues outside Munich
package airhacks.flightplanner.workshops;
