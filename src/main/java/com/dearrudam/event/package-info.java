/// # Event
/// > Tech events that host calls for papers.
///
/// ## Boundary
/// - `list-events` — list every registered event
/// - `get-event` — return an event by id
/// - `create-event` — register a new event from name, description, start instant, and end instant, owned by the caller
///
/// ## Requirements
///
/// ### R1 List events
/// - R1.1 — The capability shall return every registered event as a summary containing `id`, `name`, `startAt`, and `endAt` (200).
/// - R1.2 — The capability shall order the listing by scheduled start.
/// - R1.3 — The capability shall serve event listings without requiring authentication.
///
/// ### R2 Get an event
/// - R2.1 — When an existing event id is requested, the capability shall return the event with `id`, `name`, `description`, `startAt`, `endAt`, `ownerId`, and `ownerName` (200).
/// - R2.2 — If the event id does not exist, then the capability shall respond that the event was not found (404).
/// - R2.3 — The capability shall serve event reads without requiring authentication.
///
/// ### R3 Create an event
/// - R3.1 — When an authenticated coordinator submits a non-blank name, a non-blank description, a start instant, and an end instant, the capability shall create the event owned by the caller and respond as created (201) with `id`, `name`, `description`, `startAt`, `endAt`, `ownerId`, and `ownerName`.
/// - R3.2 — If the end instant is not after the start instant, then the capability shall reject the request (400).
/// - R3.3 — If the name or description is missing or blank, or the start or end instant is missing, then the capability shall reject the input as a validation error identifying the offending field (400).
/// - R3.4 — If the caller is not an authenticated coordinator, then the capability shall reject the request.
///
/// ## HTTP binding
///
/// ### Representations
/// - `EventSummary` — `{ id, name, startAt, endAt }`
/// - `EventDetails` — `{ id, name, description, startAt, endAt, ownerId, ownerName }`
/// - `EventCreateRequest` — `{ name, description, startAt, endAt }`
///
/// ### Operations
/// - `list-events` → `GET {apiBase}/events`
///   - success: `200 EventSummary[]`
/// - `get-event` → `GET {apiBase}/events/{id}`
///   - success: `200 EventDetails`
///   - errors: `404`
/// - `create-event` → `POST {apiBase}/events`
///   - request: `EventCreateRequest`
///   - success: `201 EventDetails`
///   - errors: `400`, `401`, `403`
/// ## Entities
/// - Event
///
/// ## Out of scope
/// - Updating, cancelling, or deleting events
/// - Venue and organizer management
/// - CFP lifecycle (owned by the cfp capability)
/// - Proposal submission and triage
package com.dearrudam.event;
