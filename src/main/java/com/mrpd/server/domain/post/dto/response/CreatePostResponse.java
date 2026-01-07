package com.mrpd.server.domain.post.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 게시글 생성/수정 응답 DTO
 * 게시글 생성 및 수정 시 반환되는 응답 데이터입니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Builder
@Getter
public class CreatePostResponse {

    /** 게시글 ID */
    private Long id;

    /** 게시글 제목 */
    private String title;

    /** 게시글 내용 */
    private String content;

    /** 생성 일시 */
    private LocalDateTime createdAt;

    /** 게시글 이미지 URL 목록 */
    private List<String> imageUrls;

    /** 게시글 동영상 URL 목록 */
    private List<String> videoUrls;

    private Integer rating;
    private Long friendsId;
}
