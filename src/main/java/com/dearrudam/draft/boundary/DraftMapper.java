package com.dearrudam.draft.boundary;

import com.dearrudam.draft.entity.Draft;

interface DraftMapper {

    static DraftResponse response(Draft draft) {
        return new DraftResponse(
                draft.id,
                draft.title,
                draft.abstractText,
                draft.level,
                draft.durationMinutes,
                draft.owner.id,
                draft.owner.name,
                draft.createdAt,
                draft.updatedAt);
    }

    static Draft.Level level(String level) {
        return level == null ? null : Draft.Level.valueOf(level);
    }
}
