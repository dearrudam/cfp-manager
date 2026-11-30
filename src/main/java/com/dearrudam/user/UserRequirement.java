package com.dearrudam.user;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [com.dearrudam.user] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface UserRequirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When a registration with name, email, password, and optional bio arrives with an email that has no account, the capability shall create an account holding the speaker role and respond with the account identity, name, email, roles, and bio when present as created (201).
        R1_1("R1.1", "When a registration with name, email, password, and optional bio arrives with an email that has no account, the capability shall create an account holding the speaker role and respond with the account identity, name, email, roles, and bio when present as created (201)."),
        /// When a registration arrives for an existing account and the password matches, the capability shall add the speaker role to that account, update its name and, when provided and non-null, its bio, and respond with the account identity, name, email, roles, and bio when present (200).
        R1_2("R1.2", "When a registration arrives for an existing account and the password matches, the capability shall add the speaker role to that account, update its name and, when provided and non-null, its bio, and respond with the account identity, name, email, roles, and bio when present (200)."),
        /// If a registration arrives for an existing account and the password does not match, then the capability shall reject it as invalid credentials (401).
        R1_3("R1.3", "If a registration arrives for an existing account and the password does not match, then the capability shall reject it as invalid credentials (401)."),
        /// If the name is missing, blank, or longer than 255 characters, or the email is missing, blank, invalid, or longer than 255 characters, then the capability shall reject the registration as a validation error identifying the offending field (400).
        R1_4("R1.4", "If the name is missing, blank, or longer than 255 characters, or the email is missing, blank, invalid, or longer than 255 characters, then the capability shall reject the registration as a validation error identifying the offending field (400)."),
        /// The capability shall normalize the account email by trimming whitespace and lowercasing it before storing or looking it up.
        R1_5("R1.5", "The capability shall normalize the account email by trimming whitespace and lowercasing it before storing or looking it up."),
        /// If the password is missing, blank, longer than 128 characters, or does not contain at least 3 digits, at least 3 ASCII letters including at least 1 uppercase letter, and at least 2 characters from `!@#$%&_`, then the capability shall reject the registration as a validation error identifying `password` (400); characters outside that special set are allowed.
        R1_6("R1.6", "If the password is missing, blank, longer than 128 characters, or does not contain at least 3 digits, at least 3 ASCII letters including at least 1 uppercase letter, and at least 2 characters from `!@#$%&_`, then the capability shall reject the registration as a validation error identifying `password` (400); characters outside that special set are allowed."),
        /// If bio is provided and non-null but blank or longer than 1000 characters, then the capability shall reject the registration as a validation error identifying `bio` (400).
        R1_7("R1.7", "If bio is provided and non-null but blank or longer than 1000 characters, then the capability shall reject the registration as a validation error identifying `bio` (400)."),
        /// When a registration with name, email, password, and optional bio arrives with an email that has no account, the capability shall create an account holding the coordinator role and respond with the account identity, name, email, roles, and bio when present as created (201).
        R2_1("R2.1", "When a registration with name, email, password, and optional bio arrives with an email that has no account, the capability shall create an account holding the coordinator role and respond with the account identity, name, email, roles, and bio when present as created (201)."),
        /// When a registration arrives for an existing account and the password matches, the capability shall add the coordinator role to that account, update its name and, when provided and non-null, its bio, and respond with the account identity, name, email, roles, and bio when present (200).
        R2_2("R2.2", "When a registration arrives for an existing account and the password matches, the capability shall add the coordinator role to that account, update its name and, when provided and non-null, its bio, and respond with the account identity, name, email, roles, and bio when present (200)."),
        /// If a registration arrives for an existing account and the password does not match, then the capability shall reject it as invalid credentials (401).
        R2_3("R2.3", "If a registration arrives for an existing account and the password does not match, then the capability shall reject it as invalid credentials (401)."),
        /// If the name is missing, blank, or longer than 255 characters, or the email is missing, blank, invalid, or longer than 255 characters, then the capability shall reject the registration as a validation error identifying the offending field (400).
        R2_4("R2.4", "If the name is missing, blank, or longer than 255 characters, or the email is missing, blank, invalid, or longer than 255 characters, then the capability shall reject the registration as a validation error identifying the offending field (400)."),
        /// The capability shall normalize the account email by trimming whitespace and lowercasing it before storing or looking it up.
        R2_5("R2.5", "The capability shall normalize the account email by trimming whitespace and lowercasing it before storing or looking it up."),
        /// If the password is missing, blank, longer than 128 characters, or does not contain at least 3 digits, at least 3 ASCII letters including at least 1 uppercase letter, and at least 2 characters from `!@#$%&_`, then the capability shall reject the registration as a validation error identifying `password` (400); characters outside that special set are allowed.
        R2_6("R2.6", "If the password is missing, blank, longer than 128 characters, or does not contain at least 3 digits, at least 3 ASCII letters including at least 1 uppercase letter, and at least 2 characters from `!@#$%&_`, then the capability shall reject the registration as a validation error identifying `password` (400); characters outside that special set are allowed."),
        /// If bio is provided and non-null but blank or longer than 1000 characters, then the capability shall reject the registration as a validation error identifying `bio` (400).
        R2_7("R2.7", "If bio is provided and non-null but blank or longer than 1000 characters, then the capability shall reject the registration as a validation error identifying `bio` (400)."),
        /// When a speaker listing is requested, the capability shall return the requested page of users holding the speaker role (200).
        R3_1("R3.1", "When a speaker listing is requested, the capability shall return the requested page of users holding the speaker role (200)."),
        /// When the caller is authenticated, the capability shall exclude the caller before paginating the listing; when anonymous, it shall paginate every matching user.
        R3_2("R3.2", "When the caller is authenticated, the capability shall exclude the caller before paginating the listing; when anonymous, it shall paginate every matching user."),
        /// The capability shall expose only each listed user's identity and display name.
        R3_3("R3.3", "The capability shall expose only each listed user's identity and display name."),
        /// The capability shall order the listing by display name.
        R3_4("R3.4", "The capability shall order the listing by display name."),
        /// When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10.
        R3_5("R3.5", "When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10."),
        /// The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals after caller exclusion and reporting zero total pages for an empty listing.
        R3_6("R3.6", "The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals after caller exclusion and reporting zero total pages for an empty listing."),
        /// If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200).
        R3_7("R3.7", "If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200)."),
        /// When a coordinator listing is requested, the capability shall return the requested page of users holding the coordinator role (200).
        R4_1("R4.1", "When a coordinator listing is requested, the capability shall return the requested page of users holding the coordinator role (200)."),
        /// When the caller is authenticated, the capability shall exclude the caller before paginating the listing; when anonymous, it shall paginate every matching user.
        R4_2("R4.2", "When the caller is authenticated, the capability shall exclude the caller before paginating the listing; when anonymous, it shall paginate every matching user."),
        /// The capability shall expose only each listed user's identity and display name.
        R4_3("R4.3", "The capability shall expose only each listed user's identity and display name."),
        /// The capability shall order the listing by display name.
        R4_4("R4.4", "The capability shall order the listing by display name."),
        /// When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10.
        R4_5("R4.5", "When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10."),
        /// The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals after caller exclusion and reporting zero total pages for an empty listing.
        R4_6("R4.6", "The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals after caller exclusion and reporting zero total pages for an empty listing."),
        /// If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200).
        R4_7("R4.7", "If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200)."),
        /// When valid email and password credentials are submitted, the capability shall respond with an OAuth 2.0 token response containing `access_token`, `token_type` with value `Bearer`, and `expires_in` with the token lifetime in seconds (200).
        R5_1("R5.1", "When valid email and password credentials are submitted, the capability shall respond with an OAuth 2.0 token response containing `access_token`, `token_type` with value `Bearer`, and `expires_in` with the token lifetime in seconds (200)."),
        /// The issued token shall identify the account and carry its roles.
        R5_2("R5.2", "The issued token shall identify the account and carry its roles."),
        /// If the password does not match or no account exists for the email, then the capability shall reject the login as invalid credentials (401).
        R5_3("R5.3", "If the password does not match or no account exists for the email, then the capability shall reject the login as invalid credentials (401)."),
        /// If the email is missing, blank, invalid, or longer than 255 characters, or the password is missing or blank, then the capability shall reject the login as a validation error identifying the offending field (400).
        R5_4("R5.4", "If the email is missing, blank, invalid, or longer than 255 characters, or the password is missing or blank, then the capability shall reject the login as a validation error identifying the offending field (400)."),
        /// While the caller is authenticated, the capability shall return the caller's profile with identity, name, email, roles, and bio when present (200).
        R6_1("R6.1", "While the caller is authenticated, the capability shall return the caller's profile with identity, name, email, roles, and bio when present (200)."),
        /// If the caller is unauthenticated or presents an invalid token, then the capability shall reject the request (401).
        R6_2("R6.2", "If the caller is unauthenticated or presents an invalid token, then the capability shall reject the request (401)."),
        /// When a partial update of name or bio with at least one non-null field arrives, the capability shall apply only the provided non-null fields and keep the others unchanged (200).
        R7_1("R7.1", "When a partial update of name or bio with at least one non-null field arrives, the capability shall apply only the provided non-null fields and keep the others unchanged (200)."),
        /// If a provided non-null name is blank or longer than 255 characters, or a provided non-null bio is blank or longer than 1000 characters, then the capability shall reject it as a validation error identifying the offending field (400).
        R7_2("R7.2", "If a provided non-null name is blank or longer than 255 characters, or a provided non-null bio is blank or longer than 1000 characters, then the capability shall reject it as a validation error identifying the offending field (400)."),
        /// If the caller is unauthenticated or presents an invalid token, then the capability shall reject the request (401).
        R7_3("R7.3", "If the caller is unauthenticated or presents an invalid token, then the capability shall reject the request (401)."),
        /// The capability shall treat an explicitly null update field as omitted; if no non-null mutable field is provided, then the capability shall reject the update as a validation error identifying the request (400).
        R7_4("R7.4", "The capability shall treat an explicitly null update field as omitted; if no non-null mutable field is provided, then the capability shall reject the update as a validation error identifying the request (400)."),
        /// When an existing user id is requested, the capability shall return the user's public profile with identity, name, roles, and bio when present, without exposing the account email (200).
        R8_1("R8.1", "When an existing user id is requested, the capability shall return the user's public profile with identity, name, roles, and bio when present, without exposing the account email (200)."),
        /// If the user has no bio, then the capability shall omit the bio from the response.
        R8_2("R8.2", "If the user has no bio, then the capability shall omit the bio from the response."),
        /// If the user id does not exist, then the capability shall respond that the user was not found (404).
        R8_3("R8.3", "If the user id does not exist, then the capability shall respond that the user was not found (404)."),
        /// The capability shall serve public profiles without requiring authentication.
        R8_4("R8.4", "The capability shall serve public profiles without requiring authentication.");

        private final String id;
        private final String statement;

        Rn(String id, String statement) {
            this.id = id;
            this.statement = statement;
        }

        public String statement() {
            return statement;
        }

        @Override
        public String toString() {
            return id;
        }
    }

    Rn[] value();
}
