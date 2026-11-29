/// # User
/// > Speaker and coordinator accounts: registration, directory listing, authentication, and profiles.
///
/// ## Boundary
/// - `register-speaker` — create a speaker account from name, email, password, and optional bio, or add the speaker role to an existing account
/// - `register-coordinator` — create a coordinator account from name, email, password, and optional bio, or add the coordinator role to an existing account
/// - `list-speakers` — list a page of users holding the speaker role
/// - `list-coordinators` — list a page of users holding the coordinator role
/// - `login` — exchange email and password credentials for a bearer token
/// - `get-own-profile` — return the authenticated caller's profile
/// - `update-own-profile` — update the caller's name and bio
/// - `get-public-profile` — return a user's public profile by id
///
/// ## Requirements
///
/// ### R1 Register a speaker
/// - R1.1 — When a registration with name, email, password, and optional bio arrives with an email that has no account, the capability shall create an account holding the speaker role and respond with the account identity, name, email, roles, and bio when present as created (201).
/// - R1.2 — When a registration arrives for an existing account and the password matches, the capability shall add the speaker role to that account, update its name and, when provided and non-null, its bio, and respond with the account identity, name, email, roles, and bio when present (200).
/// - R1.3 — If a registration arrives for an existing account and the password does not match, then the capability shall reject it as invalid credentials (401).
/// - R1.4 — If the name is missing, blank, or longer than 255 characters, or the email is missing, blank, invalid, or longer than 255 characters, then the capability shall reject the registration as a validation error identifying the offending field (400).
/// - R1.5 — The capability shall normalize the account email by trimming whitespace and lowercasing it before storing or looking it up.
/// - R1.6 — If the password is missing, blank, longer than 128 characters, or does not contain at least 3 digits, at least 3 ASCII letters including at least 1 uppercase letter, and at least 2 characters from `!@#$%&_`, then the capability shall reject the registration as a validation error identifying `password` (400); characters outside that special set are allowed.
/// - R1.7 — If bio is provided and non-null but blank or longer than 1000 characters, then the capability shall reject the registration as a validation error identifying `bio` (400).
///
/// ### R2 Register a coordinator
/// - R2.1 — When a registration with name, email, password, and optional bio arrives with an email that has no account, the capability shall create an account holding the coordinator role and respond with the account identity, name, email, roles, and bio when present as created (201).
/// - R2.2 — When a registration arrives for an existing account and the password matches, the capability shall add the coordinator role to that account, update its name and, when provided and non-null, its bio, and respond with the account identity, name, email, roles, and bio when present (200).
/// - R2.3 — If a registration arrives for an existing account and the password does not match, then the capability shall reject it as invalid credentials (401).
/// - R2.4 — If the name is missing, blank, or longer than 255 characters, or the email is missing, blank, invalid, or longer than 255 characters, then the capability shall reject the registration as a validation error identifying the offending field (400).
/// - R2.5 — The capability shall normalize the account email by trimming whitespace and lowercasing it before storing or looking it up.
/// - R2.6 — If the password is missing, blank, longer than 128 characters, or does not contain at least 3 digits, at least 3 ASCII letters including at least 1 uppercase letter, and at least 2 characters from `!@#$%&_`, then the capability shall reject the registration as a validation error identifying `password` (400); characters outside that special set are allowed.
/// - R2.7 — If bio is provided and non-null but blank or longer than 1000 characters, then the capability shall reject the registration as a validation error identifying `bio` (400).
///
/// ### R3 List speakers
/// - R3.1 — When a speaker listing is requested, the capability shall return the requested page of users holding the speaker role (200).
/// - R3.2 — When the caller is authenticated, the capability shall exclude the caller before paginating the listing; when anonymous, it shall paginate every matching user.
/// - R3.3 — The capability shall expose only each listed user's identity and display name.
/// - R3.4 — The capability shall order the listing by display name.
/// - R3.5 — When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10.
/// - R3.6 — The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals after caller exclusion and reporting zero total pages for an empty listing.
/// - R3.7 — If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200).
///
/// ### R4 List coordinators
/// - R4.1 — When a coordinator listing is requested, the capability shall return the requested page of users holding the coordinator role (200).
/// - R4.2 — When the caller is authenticated, the capability shall exclude the caller before paginating the listing; when anonymous, it shall paginate every matching user.
/// - R4.3 — The capability shall expose only each listed user's identity and display name.
/// - R4.4 — The capability shall order the listing by display name.
/// - R4.5 — When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10.
/// - R4.6 — The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals after caller exclusion and reporting zero total pages for an empty listing.
/// - R4.7 — If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200).
///
/// ### R5 Login
/// - R5.1 — When valid email and password credentials are submitted, the capability shall respond with an OAuth 2.0 token response containing `access_token`, `token_type` with value `Bearer`, and `expires_in` with the token lifetime in seconds (200).
/// - R5.2 — The issued token shall identify the account and carry its roles.
/// - R5.3 — If the password does not match or no account exists for the email, then the capability shall reject the login as invalid credentials (401).
/// - R5.4 — If the email is missing, blank, invalid, or longer than 255 characters, or the password is missing or blank, then the capability shall reject the login as a validation error identifying the offending field (400).
///
/// ### R6 Get own profile
/// - R6.1 — While the caller is authenticated, the capability shall return the caller's profile with identity, name, email, roles, and bio when present (200).
/// - R6.2 — If the caller is unauthenticated or presents an invalid token, then the capability shall reject the request (401).
///
/// ### R7 Update own profile
/// - R7.1 — When a partial update of name or bio with at least one non-null field arrives, the capability shall apply only the provided non-null fields and keep the others unchanged (200).
/// - R7.2 — If a provided non-null name is blank or longer than 255 characters, or a provided non-null bio is blank or longer than 1000 characters, then the capability shall reject it as a validation error identifying the offending field (400).
/// - R7.3 — If the caller is unauthenticated or presents an invalid token, then the capability shall reject the request (401).
/// - R7.4 — The capability shall treat an explicitly null update field as omitted; if no non-null mutable field is provided, then the capability shall reject the update as a validation error identifying the request (400).
///
/// ### R8 Get public profile
/// - R8.1 — When an existing user id is requested, the capability shall return the user's public profile with identity, name, roles, and bio when present, without exposing the account email (200).
/// - R8.2 — If the user has no bio, then the capability shall omit the bio from the response.
/// - R8.3 — If the user id does not exist, then the capability shall respond that the user was not found (404).
/// - R8.4 — The capability shall serve public profiles without requiring authentication.
///
/// ## HTTP binding
///
/// ### Representations
/// - `Account` — `{ id, name, email, roles, bio? }`
/// - `PublicProfile` — `{ id, name, roles, bio? }`
/// - `UserSummary` — `{ id, name }`
/// - `UserSummaryPage` — `{ items, page, size, totalItems, totalPages }`, where `items` is `UserSummary[]` and `page` is 1-based
/// - `RegistrationRequest` — `{ name, email, password, bio? }`
/// - `LoginRequest` — `{ email, password }`
/// - `OAuth2TokenResponse` — OAuth 2.0 token response `{ access_token, token_type, expires_in }`; `refresh_token` and `scope` are omitted because refresh tokens and scopes are out of scope
/// - `ProfileUpdateRequest` — `{ name?, bio? }`; explicit null means omitted
///
/// ### Operations
/// - `register-speaker` → `POST {apiBase}/speakers`
///   - request: `RegistrationRequest`
///   - success: `201 Account` for a new account; `200 Account` when adding the speaker role
///   - errors: `400`, `401`
/// - `register-coordinator` → `POST {apiBase}/coordinators`
///   - request: `RegistrationRequest`
///   - success: `201 Account` for a new account; `200 Account` when adding the coordinator role
///   - errors: `400`, `401`
/// - `list-speakers` → `GET {apiBase}/speakers`
///   - query: optional `page` (default `1`) and `size` (default `10`)
///   - success: `200 UserSummaryPage`
/// - `list-coordinators` → `GET {apiBase}/coordinators`
///   - query: optional `page` (default `1`) and `size` (default `10`)
///   - success: `200 UserSummaryPage`
/// - `login` → `POST {apiBase}/auth/login`
///   - request: `LoginRequest`
///   - success: `200 OAuth2TokenResponse` with headers `Cache-Control: no-store` and `Pragma: no-cache`
///   - errors: `400`, `401`
/// - `get-own-profile` → `GET {apiBase}/users/me`
///   - success: `200 Account`
///   - errors: `401`
/// - `update-own-profile` → `PUT {apiBase}/users/me`
///   - request: `ProfileUpdateRequest`
///   - success: `200 Account`
///   - errors: `400`, `401`
/// - `get-public-profile` → `GET {apiBase}/users/{id}`
///   - success: `200 PublicProfile`
///   - errors: `404`
/// ## Entities
/// - User
/// - Role
///
/// ## Out of scope
/// - Password reset, email verification, and account recovery
/// - Account deletion and administrative user management
/// - Token refresh and revocation
/// - Coordinator invitation or approval workflow
package com.dearrudam.user;
