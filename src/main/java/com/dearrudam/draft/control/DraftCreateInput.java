package com.dearrudam.draft.control;

import com.dearrudam.draft.entity.Draft;

public record DraftCreateInput(String title, String abstractText, Draft.Level level, int durationMinutes) {
}
