package com.dearrudam.draft.boundary;

import com.dearrudam.draft.control.DraftPage;
import com.dearrudam.draft.entity.Draft;

interface DraftRepresentationMapper {

    static DraftResponse draft(Draft draft) {
        return new DraftResponse(draft.id, draft.title, draft.abstractText, draft.level.name(), draft.durationMinutes);
    }

    static DraftPageResponse page(DraftPage page) {
        var items = page.items().stream().map(DraftRepresentationMapper::draft).toList();
        return new DraftPageResponse(items, page.page(), page.size(), page.totalItems(), page.totalPages());
    }
}
