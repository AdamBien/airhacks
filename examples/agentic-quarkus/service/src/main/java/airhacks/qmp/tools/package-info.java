/// # Tools
/// > Hold the four self-contained tools the agent may use, which only compute or look up and change nothing.
///
/// ## Decisions
/// - D1 — The tools are trivial and carry no business meaning. _(rejected: tools over a business domain)_
/// - D2 — Each tool is a plain method declared with `@Tool`, one class per tool. _(rejected: one class holding all four tools)_
/// - D3 — The calculation takes two numbers and one of four operations, decimals allowed. _(rejected: a written expression; whole numbers only)_
/// - D4 — A calculation result is exact; only a division that does not end is rounded, half-up to 10 decimal places. _(rejected: always 2 decimal places; always 4 decimal places)_
/// - D5 — The date and time are given in the system's own zone, with the zone stated. _(rejected: always UTC; an optional zone as input)_
/// - D6 — The random number has two required bounds, both possible results. _(rejected: optional bounds defaulting to 1 to 6)_
/// - D7 — The text length counts characters. _(rejected: words; both)_
/// - D8 — Only the agent uses the tools; a developer cannot list or use them directly. _(why: an agent that uses the tools and logs each use is sufficient; rejected: a developer-facing way to list the tools and use a single one)_
package airhacks.qmp.tools;
