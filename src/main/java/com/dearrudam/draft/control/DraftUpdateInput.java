package com.dearrudam.draft.control;

import com.dearrudam.draft.entity.Draft;

public record DraftUpdateInput(String title, String abstractText, Draft.Level level, Integer durationMinutes) {
}
