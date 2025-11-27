package com.mrpd.server.domain.postcomment.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 댓글 요약 정보 응답 DTO
 * 댓글 목록 조회 및 게시글 조회 시 댓글 정보를 포함할 때 사용됩니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Builder
@Getter
public class PostCommentSummaryResponse {

    /** 댓글 ID */
    private Long id;

    /** 댓글 내용 */
    private String comment;

    /** 작성자 닉네임 */
    private String author;

    /** 생성 일시 */
    private LocalDateTime createdAt;
}
