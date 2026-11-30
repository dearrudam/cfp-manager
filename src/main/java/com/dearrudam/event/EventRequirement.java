package com.dearrudam.event;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [com.dearrudam.event] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EventRequirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When an event listing is requested, the capability shall return the requested page of registered events as summaries containing `id`, `name`, `startAt`, and `endAt` (200).
        R1_1("R1.1", "When an event listing is requested, the capability shall return the requested page of registered events as summaries containing `id`, `name`, `startAt`, and `endAt` (200)."),
        /// The capability shall order the listing by scheduled start before paginating it.
        R1_2("R1.2", "The capability shall order the listing by scheduled start before paginating it."),
        /// The capability shall serve event listings without requiring authentication.
        R1_3("R1.3", "The capability shall serve event listings without requiring authentication."),
        /// When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10.
        R1_4("R1.4", "When `page` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page 1; when `size` is omitted, blank, non-numeric, or not a positive integer, the capability shall use page size 10."),
        /// The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, reporting zero total pages for an empty listing.
        R1_5("R1.5", "The capability shall respond with the page items, effective page number, effective page size, total item count, and total page count, reporting zero total pages for an empty listing."),
        /// If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200).
        R1_6("R1.6", "If the effective page number exceeds the last page, then the capability shall respond with empty items and the effective page number (200)."),
        /// When an existing event id is requested, the capability shall return the event with `id`, `name`, `description`, `startAt`, `endAt`, `ownerId`, and `ownerName` (200).
        R2_1("R2.1", "When an existing event id is requested, the capability shall return the event with `id`, `name`, `description`, `startAt`, `endAt`, `ownerId`, and `ownerName` (200)."),
        /// If the event id does not exist, then the capability shall respond that the event was not found (404).
        R2_2("R2.2", "If the event id does not exist, then the capability shall respond that the event was not found (404)."),
        /// The capability shall serve event reads without requiring authentication.
        R2_3("R2.3", "The capability shall serve event reads without requiring authentication."),
        /// When an authenticated coordinator submits a non-blank name, a non-blank description, a start instant, and an end instant, the capability shall create the event owned by the caller and respond as created (201) with `id`, `name`, `description`, `startAt`, `endAt`, `ownerId`, and `ownerName`.
        R3_1("R3.1", "When an authenticated coordinator submits a non-blank name, a non-blank description, a start instant, and an end instant, the capability shall create the event owned by the caller and respond as created (201) with `id`, `name`, `description`, `startAt`, `endAt`, `ownerId`, and `ownerName`."),
        /// If the end instant is not after the start instant, then the capability shall reject the request (400).
        R3_2("R3.2", "If the end instant is not after the start instant, then the capability shall reject the request (400)."),
        /// If the name or description is missing or blank, or the start or end instant is missing, then the capability shall reject the input as a validation error identifying the offending field (400).
        R3_3("R3.3", "If the name or description is missing or blank, or the start or end instant is missing, then the capability shall reject the input as a validation error identifying the offending field (400)."),
        /// If the caller is not an authenticated coordinator, then the capability shall reject the request.
        R3_4("R3.4", "If the caller is not an authenticated coordinator, then the capability shall reject the request.");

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
