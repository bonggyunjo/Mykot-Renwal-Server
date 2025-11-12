package com.mrpd.server.domain.post.dto.response;

import com.mrpd.server.domain.post.dto.response.PostSummaryResponse;
import lombok.Builder;

import java.util.List;

/**
 * 게시글 페이지네이션 응답 DTO
 * 게시글 목록 조회 시 페이지네이션 정보를 포함하여 반환합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Builder
public record PostPageResponse(
        /** 게시글 목록 */
        List<PostSummaryResponse> posts,
        /** 현재 페이지 번호 (1부터 시작) */
        int currentPage,
        /** 전체 페이지 수 */
        int totalPages,
        /** 전체 게시글 개수 */
        long totalElements,
        /** 첫 페이지 여부 */
        boolean isFirst,
        /** 마지막 페이지 여부 */
        boolean isLast
) {}