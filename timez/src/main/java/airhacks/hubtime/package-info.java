/// # Hubtime
/// > Show the local time of major business hubs in relation to the user's current time.
///
/// ## Boundary
/// - `show-hubtimes` — list the current local time of every hub next to the user's current time
///
/// ## Requirements
/// ### R1: Show the hub times
/// - R1.1 — When a user requests the hub times, the BC shall list one hub line for each hub. _(why: one glance replaces a lookup per hub when the user schedules a meeting)_
/// - R1.2 — The BC shall show the hub name and the local time of the hub in each hub line.
/// - R1.3 — The BC shall show each local time as a 24-hour time in the form `HH:mm`.
/// - R1.4 — The BC shall show in each hub line the difference between the hub time and the user's time as signed hours and minutes, such as `+4:30`, `-6:00`, `+0:00`.
/// - R1.5 — While a hub is on the calendar day after the user's calendar day, the BC shall mark the hub line with `+1d`.
/// - R1.6 — While a hub is on the calendar day before the user's calendar day, the BC shall mark the hub line with `-1d`.
/// - R1.7 — The BC shall order the hub lines from west to east, ascending by the current UTC offset of each hub.
/// - R1.8 — The BC shall show a reference line with the user's time zone and the user's local time before the first hub line.
/// - R1.9 — The BC shall take the user's time zone from the system the BC runs on.
/// - R1.10 — If the user passes any input, then the BC shall reject the request with a message that names the unexpected input.
///
/// ### R2: Hubs
/// - R2.1 — The BC shall know exactly these 10 hubs: San Francisco, New York, São Paulo, London, Frankfurt, Dubai, Mumbai, Singapore, Tokyo, Sydney.
///
/// ## Entities
/// - Hub
///
/// ## Out of scope
/// - A reference time other than the current moment.
/// - A user-managed or filtered hub list.
/// - A business-hours marker.
package airhacks.hubtime;
