/// # Flights
/// > Know the flights curated for a workshop.
///
/// State lives in memory for the lifetime of the process and is lost on restart.
///
/// ## Entities
/// - Flight — one curated connection for a workshop; so far only its reference to the workshop
///
/// ## Decisions
/// - D1 — The package starts as realization for `workshops`, which rejects the removal of a workshop with curated flights. _(why: the `flights` capability is not declared yet; rejected: leaving that rule of `workshops` untested)_
package airhacks.flightplanner.flights;
