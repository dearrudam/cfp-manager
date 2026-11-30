package com.dearrudam.draft.control;

import com.dearrudam.draft.entity.Draft;
import java.util.List;

public record DraftPage(List<Draft> items, int page, int size, long totalItems, long totalPages) {
}
