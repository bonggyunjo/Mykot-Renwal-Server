package com.mrpd.server.domain.post.dto.response;

import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import lombok.Builder;

import java.util.List;

@Builder
public record PostPageResponse(
        List<PostSummaryResponse> posts,
        int currentPage,
        int totalPages,
        long totalElements,
        boolean isFirst,
        boolean isLast
) {}