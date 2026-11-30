package com.dearrudam.user.control;

import com.dearrudam.user.entity.User;
import java.util.List;

public record UserPage(List<User> items, int page, int size, long totalItems, long totalPages) {
}
