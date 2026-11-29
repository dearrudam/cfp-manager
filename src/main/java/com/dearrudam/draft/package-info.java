/// # Draft
/// > Speaker-owned talk drafts: private outlines polished before submission.
///
/// ## Boundary
/// - `list-drafts` — list a page of the caller's drafts
/// - `create-draft` — create a draft for the caller from title, abstract, level, and duration in minutes
/// - `get-draft` — return one of the caller's drafts
/// - `update-draft` — update title, abstract, level, or duration in minutes of the caller's draft
/// - `delete-draft` — delete the caller's draft
///
/// ## Requirements
///
/// ### R1 List drafts
/// - R1.1 — When the caller's drafts are listed, the capability shall return the requested page containing only the caller's drafts, each represented by `id`, `title`, `abstract`, `level`, and `durationMinutes` (200).
/// - R1.2 — The capability shall order the listing with the most recently created draft first before paginating it.
/// - R1.3 — When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10.
/// - R1.4 — The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals only over the caller's drafts and reporting zero total pages for an empty listing.
/// - R1.5 — If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200).
///
/// ### R2 Create a draft
/// - R2.1 — When a speaker submits a non-blank title of at most 255 characters, a non-blank abstract, a level of `BEGINNER`, `INTERMEDIATE`, or `ADVANCED`, and an integer duration of at least 1 minute, the capability shall store the draft owned by the caller and respond as created (201) with `id`, `title`, `abstract`, `level`, and `durationMinutes`.
/// - R2.2 — If the title is missing, blank, or longer than 255 characters, the abstract is missing or blank, the level is missing or outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or the duration is missing, non-integer, or less than 1 minute, then the capability shall reject the input as a validation error identifying the offending field (400).
///
/// ### R3 Get a draft
/// - R3.1 — While the draft exists and belongs to the caller, the capability shall return it with `id`, `title`, `abstract`, `level`, and `durationMinutes` (200).
/// - R3.2 — If the draft does not exist, then the capability shall respond that the draft was not found (404).
/// - R3.3 — If the draft belongs to another user, then the capability shall reject the request as forbidden (403).
///
/// ### R4 Update a draft
/// - R4.1 — While the draft belongs to the caller, when a partial update of `title`, `abstract`, `level`, or `durationMinutes` with at least one non-null field arrives, the capability shall apply only the provided non-null fields, keep the others unchanged, and return the updated draft with `id`, `title`, `abstract`, `level`, and `durationMinutes` (200).
/// - R4.2 — If the draft does not exist, then the capability shall respond that the draft was not found (404).
/// - R4.3 — If the draft belongs to another user, then the capability shall reject the request as forbidden (403).
/// - R4.4 — If a provided non-null title is blank or longer than 255 characters, a provided non-null abstract is blank, a provided non-null level is outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or a provided non-null duration is non-integer or less than 1 minute, then the capability shall reject it as a validation error identifying the offending field (400).
/// - R4.5 — The capability shall treat an explicitly null update field as omitted; if no non-null mutable field is provided, then the capability shall reject the update as a validation error identifying the request (400).
///
/// ### R5 Delete a draft
/// - R5.1 — While the draft belongs to the caller, the capability shall delete it and respond with no content (204).
/// - R5.2 — If the draft does not exist, then the capability shall respond that the draft was not found (404).
/// - R5.3 — If the draft belongs to another user, then the capability shall reject the request as forbidden (403).
///
/// ### R6 Speaker access
/// - R6.1 — The capability shall restrict every draft operation to authenticated speakers.
///
/// ## HTTP binding
///
/// ### Representations
/// - `Draft` — `{ id, title, abstract, level, durationMinutes }`
/// - `DraftPage` — `{ items, page, size, totalItems, totalPages }`, where `items` is `Draft[]` and `page` is 1-based
/// - `DraftCreateRequest` — `{ title, abstract, level, durationMinutes }`
/// - `DraftUpdateRequest` — `{ title?, abstract?, level?, durationMinutes? }`; explicit null means omitted
///
/// ### Operations
/// - `list-drafts` → `GET {apiBase}/drafts`
///   - query: optional `page` (default `1`) and `size` (default `10`)
///   - success: `200 DraftPage`
///   - errors: `401`, `403`
/// - `create-draft` → `POST {apiBase}/drafts`
///   - request: `DraftCreateRequest`
///   - success: `201 Draft`
///   - errors: `400`, `401`, `403`
/// - `get-draft` → `GET {apiBase}/drafts/{id}`
///   - success: `200 Draft`
///   - errors: `401`, `403`, `404`
/// - `update-draft` → `PUT {apiBase}/drafts/{id}`
///   - request: `DraftUpdateRequest`
///   - success: `200 Draft`
///   - errors: `400`, `401`, `403`, `404`
/// - `delete-draft` → `DELETE {apiBase}/drafts/{id}`
///   - success: `204` with no body
///   - errors: `401`, `403`, `404`
/// ## Entities
/// - Draft
///
/// ## Out of scope
/// - Submitting drafts as proposals (owned by the proposal capability)
/// - Talk scheduling and selection
package com.dearrudam.draft;
