package com.dearrudam.draft;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [com.dearrudam.draft] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DraftRequirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When the caller's drafts are listed, the capability shall return the requested page containing only the caller's drafts, each represented by `id`, `title`, `abstract`, `level`, and `durationMinutes` (200).
        R1_1("R1.1", "When the caller's drafts are listed, the capability shall return the requested page containing only the caller's drafts, each represented by `id`, `title`, `abstract`, `level`, and `durationMinutes` (200)."),
        /// The capability shall order the listing with the most recently created draft first before paginating it.
        R1_2("R1.2", "The capability shall order the listing with the most recently created draft first before paginating it."),
        /// When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10.
        R1_3("R1.3", "When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10."),
        /// The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals only over the caller's drafts and reporting zero total pages for an empty listing.
        R1_4("R1.4", "The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, calculating totals only over the caller's drafts and reporting zero total pages for an empty listing."),
        /// If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200).
        R1_5("R1.5", "If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200)."),
        /// When a speaker submits a non-blank title of at most 255 characters, a non-blank abstract, a level of `BEGINNER`, `INTERMEDIATE`, or `ADVANCED`, and an integer duration of at least 1 minute, the capability shall store the draft owned by the caller and respond as created (201) with `id`, `title`, `abstract`, `level`, and `durationMinutes`.
        R2_1("R2.1", "When a speaker submits a non-blank title of at most 255 characters, a non-blank abstract, a level of `BEGINNER`, `INTERMEDIATE`, or `ADVANCED`, and an integer duration of at least 1 minute, the capability shall store the draft owned by the caller and respond as created (201) with `id`, `title`, `abstract`, `level`, and `durationMinutes`."),
        /// If the title is missing, blank, or longer than 255 characters, the abstract is missing or blank, the level is missing or outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or the duration is missing, non-integer, or less than 1 minute, then the capability shall reject the input as a validation error identifying the offending field (400).
        R2_2("R2.2", "If the title is missing, blank, or longer than 255 characters, the abstract is missing or blank, the level is missing or outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or the duration is missing, non-integer, or less than 1 minute, then the capability shall reject the input as a validation error identifying the offending field (400)."),
        /// While the draft exists and belongs to the caller, the capability shall return it with `id`, `title`, `abstract`, `level`, and `durationMinutes` (200).
        R3_1("R3.1", "While the draft exists and belongs to the caller, the capability shall return it with `id`, `title`, `abstract`, `level`, and `durationMinutes` (200)."),
        /// If the draft does not exist, then the capability shall respond that the draft was not found (404).
        R3_2("R3.2", "If the draft does not exist, then the capability shall respond that the draft was not found (404)."),
        /// If the draft belongs to another user, then the capability shall reject the request as forbidden (403).
        R3_3("R3.3", "If the draft belongs to another user, then the capability shall reject the request as forbidden (403)."),
        /// While the draft belongs to the caller, when a partial update of `title`, `abstract`, `level`, or `durationMinutes` with at least one non-null field arrives, the capability shall apply only the provided non-null fields, keep the others unchanged, and return the updated draft with `id`, `title`, `abstract`, `level`, and `durationMinutes` (200).
        R4_1("R4.1", "While the draft belongs to the caller, when a partial update of `title`, `abstract`, `level`, or `durationMinutes` with at least one non-null field arrives, the capability shall apply only the provided non-null fields, keep the others unchanged, and return the updated draft with `id`, `title`, `abstract`, `level`, and `durationMinutes` (200)."),
        /// If the draft does not exist, then the capability shall respond that the draft was not found (404).
        R4_2("R4.2", "If the draft does not exist, then the capability shall respond that the draft was not found (404)."),
        /// If the draft belongs to another user, then the capability shall reject the request as forbidden (403).
        R4_3("R4.3", "If the draft belongs to another user, then the capability shall reject the request as forbidden (403)."),
        /// If a provided non-null title is blank or longer than 255 characters, a provided non-null abstract is blank, a provided non-null level is outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or a provided non-null duration is non-integer or less than 1 minute, then the capability shall reject it as a validation error identifying the offending field (400).
        R4_4("R4.4", "If a provided non-null title is blank or longer than 255 characters, a provided non-null abstract is blank, a provided non-null level is outside `BEGINNER`, `INTERMEDIATE`, and `ADVANCED`, or a provided non-null duration is non-integer or less than 1 minute, then the capability shall reject it as a validation error identifying the offending field (400)."),
        /// The capability shall treat an explicitly null update field as omitted; if no non-null mutable field is provided, then the capability shall reject the update as a validation error identifying the request (400).
        R4_5("R4.5", "The capability shall treat an explicitly null update field as omitted; if no non-null mutable field is provided, then the capability shall reject the update as a validation error identifying the request (400)."),
        /// While the draft belongs to the caller, the capability shall delete it and respond with no content (204).
        R5_1("R5.1", "While the draft belongs to the caller, the capability shall delete it and respond with no content (204)."),
        /// If the draft does not exist, then the capability shall respond that the draft was not found (404).
        R5_2("R5.2", "If the draft does not exist, then the capability shall respond that the draft was not found (404)."),
        /// If the draft belongs to another user, then the capability shall reject the request as forbidden (403).
        R5_3("R5.3", "If the draft belongs to another user, then the capability shall reject the request as forbidden (403)."),
        /// The capability shall restrict every draft operation to authenticated speakers.
        R6_1("R6.1", "The capability shall restrict every draft operation to authenticated speakers.");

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
