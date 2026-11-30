/// # CFP Manager
/// > Manage speakers, coordinators, events, calls for papers, proposals, and evaluations.
///
/// ## Components
/// - `event`, `draft`, `cfp`, `proposal`, and `evaluation` may use `user` for identity, authentication, and roles; `user` never depends on them.
/// - `cfp` may consult `event` to validate ownership and event existence.
/// - `proposal` may consult `event`, `cfp`, and `draft` to validate submissions and optionally preserve draft copies.
/// - `cfp` may call `proposal` only to move submitted proposals to evaluation when the CFP closes.
/// - `evaluation` may consult `proposal` and `cfp` to validate evaluation permissions and lifecycle state.
///
/// ## HTTP contract
/// - `{apiBase}` means `/api/v{major}`; the current major version is `v1`, so `{apiBase}` currently resolves to `/api/v1`.
/// - Capability HTTP bindings declare paths relative to `{apiBase}`.
/// - Request and response bodies use JSON encoded as UTF-8.
/// - JSON property names use lower camel case unless an external protocol or format standard mandates different names.
/// - Date-time values are serialized as ISO-8601 strings.
/// - Optional fields with JSON null are omitted unless a capability spec explicitly states otherwise.
/// - Protected operations use `Authorization: Bearer <token>`.
/// - Error responses are JSON objects with required string property `error` and optional string property `field`.
/// - Validation errors include `field` when the failure belongs to a specific input field.
///
/// ## System invariants
/// - S1 — If input validation fails, then the system shall reject the request with status 400 and the standard error representation.
/// - S2 — If a protected operation is called without a valid bearer token, then the system shall reject the request with status 401.
/// - S3 — If the caller is authenticated but lacks the required role, ownership, or permission, then the system shall reject the request with status 403.
/// - S4 — The system shall expose public HTTP endpoints under `/api/v{major}`.
///
/// ## Ubiquitous language
/// - Speaker — a user who prepares drafts and submits proposals.
/// - Coordinator — a user who owns events and manages their calls for papers.
/// - Event — a tech event that can host one call for papers.
/// - Call for papers — the submission window of an event.
/// - Submission deadline — the latest instant at which a call for papers accepts proposals, never after the event's start.
/// - Draft — a speaker-owned working copy of a talk.
/// - Proposal — a talk submitted to a call for papers.
/// - Committee member — a user allowed to evaluate proposals for a call for papers.
/// - Evaluation — a committee member's score for a proposal under evaluation.
///
/// ## Decisions
/// - D1 — Capability specs include their HTTP bindings. _(why: makes each spec sufficient for implementation; rejected: hand-maintained OpenAPI as a separate source of truth)_
/// - D2 — Public API versioning uses major versions in the URL path. _(why: visible, simple, and cache-friendly; rejected: media-type versioning, header-only versioning)_
/// - D3 — CFP closing is always owner-initiated; the submission deadline gates submissions but never triggers an automatic close, and reads never derive a CFP's status from its deadline. _(why: keeps the system purely reactive with no scheduler infrastructure, the evaluation transition a single auditable event, and a single source of truth for lifecycle state; rejected: scheduler-based automatic closing, lazily derived status)_
///
/// ## Stack
/// - quarkus · base package `com.dearrudam`
package com.dearrudam;
