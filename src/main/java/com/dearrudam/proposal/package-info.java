/// # Proposal
/// > Talk proposals submitted by speakers to an open call for papers.
///
/// ## Boundary
/// - `create-proposal` — submit a proposal with title, abstract, level, and duration in minutes to an event's open CFP
/// - `list-my-proposals` — list a page of the caller's proposals
/// - `get-proposal` — return a proposal by id
/// - `update-proposal` — replace a proposal's title, abstract, level, and duration in minutes
/// - `add-co-speaker` — add a co-speaker to a proposal by user id
///
/// ## Requirements
///
/// ### R1 Create a proposal
/// - R1.1 — When a speaker submits an existing `eventId`, a non-blank title of at most 255 characters, a non-blank abstract, a level of `BEGINNER`, `INTERMEDIATE`, or `ADVANCED`, and an integer duration of at least 1 minute for an event whose CFP is open and whose submission deadline has not passed, the capability shall store it as `SUBMITTED` and respond as created (201) with the proposal representation.
/// - R1.2 — If the submission requests a draft copy with `saveAsDraft` true, then the capability shall also keep a draft with the same title, abstract, level, and duration for the speaker, and the proposal representation shall include the copied draft identity as `draftId`.
/// - R1.3 — If the event does not exist, then the capability shall respond that the event was not found (404); if the event has no CFP, then the capability shall respond that the CFP was not found (404); if the CFP is not open, then the capability shall reject the submission as a conflict (409).
/// - R1.4 — If `eventId` is missing, the title is missing, blank, or longer than 255 characters, the abstract is missing or blank, the level is missing or outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or the duration is missing, non-integer, or less than 1 minute, then the capability shall reject the input as a validation error identifying the offending field (400).
/// - R1.5 — If the caller is not an authenticated speaker, then the capability shall reject the request.
/// - R1.6 — If `saveAsDraft` is omitted or false, then the capability shall not keep a draft copy.
/// - R1.7 — If a submission arrives after the CFP's submission deadline, then the capability shall reject it as a conflict (409), even while the CFP is open.
///
/// ### R2 List my proposals
/// - R2.1 — When the caller's proposals are listed, the capability shall return the requested page containing only the caller's proposals using the proposal representation (200).
/// - R2.2 — If the caller is not an authenticated speaker, then the capability shall reject the request.
/// - R2.3 — The capability shall order the listing with the most recently created proposal first before paginating it.
/// - R2.4 — When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10.
/// - R2.5 — The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals only over the caller's proposals and reporting zero total pages for an empty listing.
/// - R2.6 — If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200).
///
/// ### R3 Get a proposal
/// - R3.1 — While the proposal exists, the capability shall return the proposal representation to any authenticated caller (200).
/// - R3.2 — If the caller is unauthenticated, then the capability shall reject the request (401).
/// - R3.3 — If the proposal does not exist, then the capability shall respond that the proposal was not found (404).
///
/// ### R4 Update a proposal
/// - R4.1 — While the caller owns the proposal and its CFP is open, when a non-blank title of at most 255 characters, a non-blank abstract, a level of `BEGINNER`, `INTERMEDIATE`, or `ADVANCED`, and an integer duration of at least 1 minute are submitted, the capability shall replace its title, abstract, level, and duration, keep its status, and return the proposal representation (200).
/// - R4.2 — If the caller does not own the proposal, then the capability shall reject the request as forbidden (403).
/// - R4.3 — If the proposal's CFP is not open, then the capability shall reject the update as a conflict (409).
/// - R4.4 — If the proposal does not exist, then the capability shall respond that the proposal was not found (404).
/// - R4.5 — If the caller is not an authenticated speaker, then the capability shall reject the request.
/// - R4.6 — If the title is missing, blank, or longer than 255 characters, the abstract is missing or blank, the level is missing or outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or the duration is missing, non-integer, or less than 1 minute, then the capability shall reject the update input as a validation error identifying the offending field (400).
///
/// ### R5 Add a co-speaker
/// - R5.1 — While the caller owns the proposal and its CFP is open, when an existing user is added by `userId`, the capability shall record the co-speaker and respond as created (201) with the complete proposal representation.
/// - R5.2 — If the user is already a co-speaker, then the capability shall reject the request as a conflict (409).
/// - R5.3 — If the user is the proposal owner, then the capability shall reject the request as a conflict (409).
/// - R5.4 — If the user does not exist, then the capability shall respond that the user was not found (404).
/// - R5.5 — If the proposal does not exist, then the capability shall respond that the proposal was not found (404).
/// - R5.6 — If the caller does not own the proposal, then the capability shall reject the request as forbidden (403).
/// - R5.7 — If the proposal's CFP is not open, then the capability shall reject the request as a conflict (409).
/// - R5.8 — If the caller is not an authenticated speaker, then the capability shall reject the request.
///
/// ### R6 Proposal representation
/// - R6.1 — The capability shall represent a proposal with `id`, `title`, `abstract`, `level`, `durationMinutes`, `status`, `cfpId`, `eventId`, `owner` containing user `id` and `name`, `speakers` containing each co-speaker's user `id` and `name`, and `draftId` when a draft copy exists, without exposing creation or update timestamps.
/// - R6.2 — The capability shall represent proposal status as exactly `SUBMITTED`, `EVAL`, `APPROVED`, or `REJECTED`.
///
/// ## HTTP binding
///
/// ### Representations
/// - `UserReference` — `{ id, name }`
/// - `Proposal` — `{ id, title, abstract, level, durationMinutes, status, cfpId, eventId, owner, speakers, draftId? }`, where `owner` is a `UserReference` and `speakers` is a `UserReference[]`
/// - `ProposalPage` — `{ items, page, size, totalItems, totalPages }`, where `items` is `Proposal[]` and `page` is 1-based
/// - `ProposalCreateRequest` — `{ eventId, title, abstract, level, durationMinutes, saveAsDraft? }`
/// - `ProposalUpdateRequest` — `{ title, abstract, level, durationMinutes }`
/// - `CoSpeakerAddRequest` — `{ userId }`
///
/// ### Operations
/// - `create-proposal` → `POST {apiBase}/proposals`
///   - request: `ProposalCreateRequest`
///   - success: `201 Proposal`
///   - errors: `400`, `401`, `403`, `404`, `409`
/// - `list-my-proposals` → `GET {apiBase}/proposals/mine`
///   - query: optional `page` (default `1`) and `size` (default `10`)
///   - success: `200 ProposalPage`
///   - errors: `401`, `403`
/// - `get-proposal` → `GET {apiBase}/proposals/{id}`
///   - success: `200 Proposal`
///   - errors: `401`, `404`
/// - `update-proposal` → `PUT {apiBase}/proposals/{id}`
///   - request: `ProposalUpdateRequest`
///   - success: `200 Proposal`
///   - errors: `400`, `401`, `403`, `404`, `409`
/// - `add-co-speaker` → `POST {apiBase}/proposals/{id}/speakers`
///   - request: `CoSpeakerAddRequest`
///   - success: `201 Proposal`
///   - errors: `400`, `401`, `403`, `404`, `409`
/// ## Entities
/// - Proposal
/// - ProposalSpeaker
/// - ProposalStatus
/// - TalkLevel
///
/// ## Out of scope
/// - Reviewer decisions on proposals (accept/reject triage)
/// - CFP lifecycle (owned by the cfp capability)
/// - Draft editing (owned by the draft capability)
package com.dearrudam.proposal;
