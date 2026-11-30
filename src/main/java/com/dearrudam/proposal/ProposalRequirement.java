package com.dearrudam.proposal;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [com.dearrudam.proposal] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ProposalRequirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When a speaker submits an existing `eventId`, a non-blank title of at most 255 characters, a non-blank abstract, a level of `BEGINNER`, `INTERMEDIATE`, or `ADVANCED`, and an integer duration of at least 1 minute for an event whose CFP is open and whose submission deadline has not passed, the capability shall store it as `SUBMITTED` and respond as created (201) with the proposal representation.
        R1_1("R1.1", "When a speaker submits an existing `eventId`, a non-blank title of at most 255 characters, a non-blank abstract, a level of `BEGINNER`, `INTERMEDIATE`, or `ADVANCED`, and an integer duration of at least 1 minute for an event whose CFP is open and whose submission deadline has not passed, the capability shall store it as `SUBMITTED` and respond as created (201) with the proposal representation."),
        /// If the submission requests a draft copy with `saveAsDraft` true, then the capability shall also keep a draft with the same title, abstract, level, and duration for the speaker, and the proposal representation shall include the copied draft identity as `draftId`.
        R1_2("R1.2", "If the submission requests a draft copy with `saveAsDraft` true, then the capability shall also keep a draft with the same title, abstract, level, and duration for the speaker, and the proposal representation shall include the copied draft identity as `draftId`."),
        /// If the event does not exist, then the capability shall respond that the event was not found (404); if the event has no CFP, then the capability shall respond that the CFP was not found (404); if the CFP is not open, then the capability shall reject the submission as a conflict (409).
        R1_3("R1.3", "If the event does not exist, then the capability shall respond that the event was not found (404); if the event has no CFP, then the capability shall respond that the CFP was not found (404); if the CFP is not open, then the capability shall reject the submission as a conflict (409)."),
        /// If `eventId` is missing, the title is missing, blank, or longer than 255 characters, the abstract is missing or blank, the level is missing or outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or the duration is missing, non-integer, or less than 1 minute, then the capability shall reject the input as a validation error identifying the offending field (400).
        R1_4("R1.4", "If `eventId` is missing, the title is missing, blank, or longer than 255 characters, the abstract is missing or blank, the level is missing or outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or the duration is missing, non-integer, or less than 1 minute, then the capability shall reject the input as a validation error identifying the offending field (400)."),
        /// If the caller is not an authenticated speaker, then the capability shall reject the request.
        R1_5("R1.5", "If the caller is not an authenticated speaker, then the capability shall reject the request."),
        /// If `saveAsDraft` is omitted or false, then the capability shall not keep a draft copy.
        R1_6("R1.6", "If `saveAsDraft` is omitted or false, then the capability shall not keep a draft copy."),
        /// If a submission arrives after the CFP's submission deadline, then the capability shall reject it as a conflict (409), even while the CFP is open.
        R1_7("R1.7", "If a submission arrives after the CFP's submission deadline, then the capability shall reject it as a conflict (409), even while the CFP is open."),
        /// When the caller's proposals are listed, the capability shall return the requested page containing only the caller's proposals using the proposal representation (200).
        R2_1("R2.1", "When the caller's proposals are listed, the capability shall return the requested page containing only the caller's proposals using the proposal representation (200)."),
        /// If the caller is not an authenticated speaker, then the capability shall reject the request.
        R2_2("R2.2", "If the caller is not an authenticated speaker, then the capability shall reject the request."),
        /// The capability shall order the listing with the most recently created proposal first before paginating it.
        R2_3("R2.3", "The capability shall order the listing with the most recently created proposal first before paginating it."),
        /// When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10.
        R2_4("R2.4", "When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10."),
        /// The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals only over the caller's proposals and reporting zero total pages for an empty listing.
        R2_5("R2.5", "The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals only over the caller's proposals and reporting zero total pages for an empty listing."),
        /// If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200).
        R2_6("R2.6", "If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200)."),
        /// While the proposal exists, the capability shall return the proposal representation to any authenticated caller (200).
        R3_1("R3.1", "While the proposal exists, the capability shall return the proposal representation to any authenticated caller (200)."),
        /// If the caller is unauthenticated, then the capability shall reject the request (401).
        R3_2("R3.2", "If the caller is unauthenticated, then the capability shall reject the request (401)."),
        /// If the proposal does not exist, then the capability shall respond that the proposal was not found (404).
        R3_3("R3.3", "If the proposal does not exist, then the capability shall respond that the proposal was not found (404)."),
        /// While the caller owns the proposal and its CFP is open, when a non-blank title of at most 255 characters, a non-blank abstract, a level of `BEGINNER`, `INTERMEDIATE`, or `ADVANCED`, and an integer duration of at least 1 minute are submitted, the capability shall replace its title, abstract, level, and duration, keep its status, and return the proposal representation (200).
        R4_1("R4.1", "While the caller owns the proposal and its CFP is open, when a non-blank title of at most 255 characters, a non-blank abstract, a level of `BEGINNER`, `INTERMEDIATE`, or `ADVANCED`, and an integer duration of at least 1 minute are submitted, the capability shall replace its title, abstract, level, and duration, keep its status, and return the proposal representation (200)."),
        /// If the caller does not own the proposal, then the capability shall reject the request as forbidden (403).
        R4_2("R4.2", "If the caller does not own the proposal, then the capability shall reject the request as forbidden (403)."),
        /// If the proposal's CFP is not open, then the capability shall reject the update as a conflict (409).
        R4_3("R4.3", "If the proposal's CFP is not open, then the capability shall reject the update as a conflict (409)."),
        /// If the proposal does not exist, then the capability shall respond that the proposal was not found (404).
        R4_4("R4.4", "If the proposal does not exist, then the capability shall respond that the proposal was not found (404)."),
        /// If the caller is not an authenticated speaker, then the capability shall reject the request.
        R4_5("R4.5", "If the caller is not an authenticated speaker, then the capability shall reject the request."),
        /// If the title is missing, blank, or longer than 255 characters, the abstract is missing or blank, the level is missing or outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or the duration is missing, non-integer, or less than 1 minute, then the capability shall reject the update input as a validation error identifying the offending field (400).
        R4_6("R4.6", "If the title is missing, blank, or longer than 255 characters, the abstract is missing or blank, the level is missing or outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or the duration is missing, non-integer, or less than 1 minute, then the capability shall reject the update input as a validation error identifying the offending field (400)."),
        /// While the caller owns the proposal and its CFP is open, when an existing user is added by `userId`, the capability shall record the co-speaker and respond as created (201) with the complete proposal representation.
        R5_1("R5.1", "While the caller owns the proposal and its CFP is open, when an existing user is added by `userId`, the capability shall record the co-speaker and respond as created (201) with the complete proposal representation."),
        /// If the user is already a co-speaker, then the capability shall reject the request as a conflict (409).
        R5_2("R5.2", "If the user is already a co-speaker, then the capability shall reject the request as a conflict (409)."),
        /// If the user is the proposal owner, then the capability shall reject the request as a conflict (409).
        R5_3("R5.3", "If the user is the proposal owner, then the capability shall reject the request as a conflict (409)."),
        /// If the user does not exist, then the capability shall respond that the user was not found (404).
        R5_4("R5.4", "If the user does not exist, then the capability shall respond that the user was not found (404)."),
        /// If the proposal does not exist, then the capability shall respond that the proposal was not found (404).
        R5_5("R5.5", "If the proposal does not exist, then the capability shall respond that the proposal was not found (404)."),
        /// If the caller does not own the proposal, then the capability shall reject the request as forbidden (403).
        R5_6("R5.6", "If the caller does not own the proposal, then the capability shall reject the request as forbidden (403)."),
        /// If the proposal's CFP is not open, then the capability shall reject the request as a conflict (409).
        R5_7("R5.7", "If the proposal's CFP is not open, then the capability shall reject the request as a conflict (409)."),
        /// If the caller is not an authenticated speaker, then the capability shall reject the request.
        R5_8("R5.8", "If the caller is not an authenticated speaker, then the capability shall reject the request."),
        /// The capability shall represent a proposal with `id`, `title`, `abstract`, `level`, `durationMinutes`, `status`, `cfpId`, `eventId`, `owner` containing user `id` and `name`, `speakers` containing each co-speaker's user `id` and `name`, and `draftId` when a draft copy exists, without exposing creation or update timestamps.
        R6_1("R6.1", "The capability shall represent a proposal with `id`, `title`, `abstract`, `level`, `durationMinutes`, `status`, `cfpId`, `eventId`, `owner` containing user `id` and `name`, `speakers` containing each co-speaker's user `id` and `name`, and `draftId` when a draft copy exists, without exposing creation or update timestamps."),
        /// The capability shall represent proposal status as exactly `SUBMITTED`, `EVAL`, `APPROVED`, or `REJECTED`.
        R6_2("R6.2", "The capability shall represent proposal status as exactly `SUBMITTED`, `EVAL`, `APPROVED`, or `REJECTED`.");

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
