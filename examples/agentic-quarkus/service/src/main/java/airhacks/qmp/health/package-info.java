/// # Health
/// > Report to the container orchestrator whether the application is live and whether it is ready.
///
/// ## Boundary
/// - `check-liveness` — ask whether the application is live
/// - `check-readiness` — ask whether the application is ready
///
/// ## Requirements
/// ### R1: Check liveness
/// - R1.1 — When the container orchestrator checks liveness, the BC shall report the application as live.
///
/// ### R2: Check readiness
/// - R2.1 — When the container orchestrator checks readiness, the BC shall report the application as ready.
///
/// ## Out of scope
/// - a health check that belongs to one business component — it lives in the boundary of that component
/// - reporting the application as not ready — a started application is always ready
package airhacks.qmp.health;
