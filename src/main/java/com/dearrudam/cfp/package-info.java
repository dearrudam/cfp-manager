/// # Call for Papers
/// > The call for papers of an event: its lifecycle and review committee.
///
/// ## Boundary
/// - `get-cfp` — return the CFP of an event
/// - `create-cfp` — create the event's CFP in closed state from an optional submission deadline
/// - `open-cfp` — open the CFP for submissions, optionally replacing its submission deadline
/// - `close-cfp` — close the CFP
/// - `update-deadline` — replace the CFP's submission deadline
/// - `list-committee` — list the CFP's committee members
/// - `add-committee-member` — add a user to the committee by user id
/// - `remove-committee-member` — remove a user from the committee
///
/// ## Requirements
///
/// ### R1 Get a CFP
/// - R1.1 — When the event exists and has a CFP, the capability shall return `id`, `eventId`, `status`, `submissionDeadline`, `acceptingSubmissions`, `openedAt` when present, and `closedAt` when present (200).
/// - R1.2 — If the event does not exist, then the capability shall respond that the event was not found (404); if the event has no CFP, then the capability shall respond that the CFP was not found (404).
/// - R1.3 — The capability shall serve CFP reads without requiring authentication.
/// - R1.4 — The capability shall represent CFP status as exactly `CLOSED` or `OPEN`.
/// - R1.5 — The capability shall represent `acceptingSubmissions` as true only while the CFP is `OPEN` and its submission deadline has not passed, and as false otherwise.
///
/// ### R2 Create a CFP
/// - R2.1 — When the event owner creates a CFP for an event that has none, providing a valid submission deadline or omitting it, the capability shall create it in `CLOSED` state and respond as created (201) with `id`, `eventId`, `status`, `submissionDeadline`, `acceptingSubmissions`, `openedAt` when present, and `closedAt` when present.
/// - R2.2 — If the event already has a CFP, then the capability shall reject the creation as a conflict (409).
/// - R2.3 — If the event does not exist, then the capability shall respond that the event was not found (404).
/// - R2.4 — If the caller is not the event owner, then the capability shall reject the request as forbidden (403).
/// - R2.5 — If the caller is unauthenticated, then the capability shall reject the request (401).
/// - R2.6 — If the submission deadline is omitted or null, then the capability shall use the event's start instant as the submission deadline.
/// - R2.7 — If the submission deadline is present but not a valid instant, or is after the event's start instant, then the capability shall reject it as a validation error identifying `submissionDeadline` (400).
///
/// ### R3 Open a CFP
/// - R3.1 — While the CFP is closed and has at least one committee member, when the owner opens it, the capability shall mark it `OPEN`, record the opening instant in `openedAt`, clear `closedAt`, and return the updated CFP representation (200).
/// - R3.2 — If the CFP is already open, then the capability shall reject the request as a conflict (409).
/// - R3.3 — If the CFP has no committee members, then the capability shall reject the opening as a conflict (409).
/// - R3.4 — If the event does not exist or has no CFP, then the capability shall respond not found (404).
/// - R3.5 — If the caller is not the event owner, then the capability shall reject the request as forbidden (403).
/// - R3.6 — If the caller is unauthenticated, then the capability shall reject the request (401).
/// - R3.7 — When the opening request provides a submission deadline, the capability shall replace the CFP's submission deadline with the provided one upon opening.
/// - R3.8 — When the opening request omits the submission deadline, the capability shall keep the current submission deadline unchanged upon opening.
/// - R3.9 — If the provided submission deadline is not a valid instant or is after the event's start instant, then the capability shall reject it as a validation error identifying `submissionDeadline` (400).
/// - R3.10 — If the effective submission deadline has passed — the provided deadline when present, otherwise the current deadline — then the capability shall reject the opening as a conflict (409).
///
/// ### R4 Close a CFP
/// - R4.1 — While the CFP is open, when the owner closes it, the capability shall mark it `CLOSED`, record the closing instant in `closedAt`, move its submitted proposals to evaluation, and return the updated CFP representation (200).
/// - R4.2 — If the CFP is already closed, then the capability shall reject the request as a conflict (409).
/// - R4.3 — If the event does not exist or has no CFP, then the capability shall respond not found (404).
/// - R4.4 — If the caller is not the event owner, then the capability shall reject the request as forbidden (403).
/// - R4.5 — If the caller is unauthenticated, then the capability shall reject the request (401).
///
/// ### R5 List the committee
/// - R5.1 — The capability shall return the CFP's committee members, each represented by membership `id`, `userId`, and member display `name` (200).
/// - R5.2 — The capability shall serve committee reads without requiring authentication.
/// - R5.3 — The capability shall order the listing by member name.
/// - R5.4 — If the event does not exist or has no CFP, then the capability shall respond not found (404).
///
/// ### R6 Add a committee member
/// - R6.1 — When the owner adds an existing user by `userId`, the capability shall record the membership and respond as created (201) with membership `id`, `userId`, and member display `name`.
/// - R6.2 — If the user is already a committee member, then the capability shall reject the request as a conflict (409).
/// - R6.3 — If the user does not exist, then the capability shall respond that the user was not found (404).
/// - R6.4 — If the event does not exist or has no CFP, then the capability shall respond not found (404).
/// - R6.5 — If the caller is not the event owner, then the capability shall reject the request as forbidden (403).
/// - R6.6 — If the caller is unauthenticated, then the capability shall reject the request (401).
///
/// ### R7 Remove a committee member
/// - R7.1 — When the owner removes a member and at least one other member remains, the capability shall delete the membership and respond with no content (204).
/// - R7.2 — If the member does not belong to the committee, then the capability shall respond that the member was not found (404).
/// - R7.3 — If the member is the last one, then the capability shall reject the removal as a conflict (409).
/// - R7.4 — If the event does not exist or has no CFP, then the capability shall respond not found (404).
/// - R7.5 — If the caller is not the event owner, then the capability shall reject the request as forbidden (403).
/// - R7.6 — If the caller is unauthenticated, then the capability shall reject the request (401).
///
/// ### R8 Update the submission deadline
/// - R8.1 — When the owner submits a valid submission deadline, the capability shall replace the CFP's submission deadline with it and return the updated CFP representation (200).
/// - R8.2 — If the submission deadline is missing, null, not a valid instant, or is after the event's start instant, then the capability shall reject it as a validation error identifying `submissionDeadline` (400).
/// - R8.3 — If the event does not exist or has no CFP, then the capability shall respond not found (404).
/// - R8.4 — If the caller is not the event owner, then the capability shall reject the request as forbidden (403).
/// - R8.5 — If the caller is unauthenticated, then the capability shall reject the request (401).
///
/// ## HTTP binding
///
/// ### Representations
/// - `Cfp` — `{ id, eventId, status, submissionDeadline, acceptingSubmissions, openedAt?, closedAt? }`
/// - `CfpCreateRequest` — `{ submissionDeadline? }`; omitted or null means the event's start instant
/// - `CfpOpenRequest` — `{ submissionDeadline? }`; omitted or null means unchanged
/// - `CfpUpdateRequest` — `{ submissionDeadline }`
/// - `CommitteeMember` — `{ id, userId, name }`
/// - `CommitteeMemberAddRequest` — `{ userId }`
///
/// ### Operations
/// - `get-cfp` → `GET {apiBase}/events/{eventId}/cfp`
///   - success: `200 Cfp`
///   - errors: `404`
/// - `create-cfp` → `POST {apiBase}/events/{eventId}/cfp`
///   - request: `CfpCreateRequest`
///   - success: `201 Cfp`
///   - errors: `400`, `401`, `403`, `404`, `409`
/// - `open-cfp` → `POST {apiBase}/events/{eventId}/cfp/open`
///   - request: `CfpOpenRequest`
///   - success: `200 Cfp`
///   - errors: `400`, `401`, `403`, `404`, `409`
/// - `close-cfp` → `POST {apiBase}/events/{eventId}/cfp/close`
///   - request: none
///   - success: `200 Cfp`
///   - errors: `401`, `403`, `404`, `409`
/// - `update-deadline` → `PUT {apiBase}/events/{eventId}/cfp`
///   - request: `CfpUpdateRequest`
///   - success: `200 Cfp`
///   - errors: `400`, `401`, `403`, `404`
/// - `list-committee` → `GET {apiBase}/events/{eventId}/cfp/committee`
///   - success: `200 CommitteeMember[]`
///   - errors: `404`
/// - `add-committee-member` → `POST {apiBase}/events/{eventId}/cfp/committee`
///   - request: `CommitteeMemberAddRequest`
///   - success: `201 CommitteeMember`
///   - errors: `401`, `403`, `404`, `409`
/// - `remove-committee-member` → `DELETE {apiBase}/events/{eventId}/cfp/committee/{userId}`
///   - success: `204` with no body
///   - errors: `401`, `403`, `404`, `409`
/// ## Entities
/// - Cfp
/// - CfpCommitteeMember
/// - CfpStatus
///
/// ## Out of scope
/// - Tracks, formats, and review criteria
/// - Proposal submission rules (owned by the proposal capability)
/// - Event registration (owned by the event capability)
/// - Reviewer decisions on proposals
/// - Automatic or scheduled closing: closing is always owner-initiated; the submission deadline gates submissions but never triggers a close
package com.dearrudam.cfp;
