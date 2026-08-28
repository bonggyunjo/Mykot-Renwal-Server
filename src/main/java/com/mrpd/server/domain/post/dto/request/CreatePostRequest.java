package com.mrpd.server.domain.post.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.domain.post.entity.PostCategory;
import com.mrpd.server.global.annotation.Translate;
import com.mrpd.server.global.validation.NoProfanity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 게시글 생성 요청 DTO 게시글 생성 및 수정 시 사용됩니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "게시글 생성 및 수정 요청 데이터")
public class CreatePostRequest {
    @Translate
    @Schema(description = "게시글 내용", example = "오늘 다녀왔는데 분위기도 좋고 서비스도 친절해서 너무 좋았어요.")
    @NotBlank(message = "내용은 필수 입력 값입니다.")
    @NoProfanity(message = "내용에 부적절한 단어가 포함되어 있습니다.")
    private String content;

    
    @Schema(description = "게시글 카테고리 (QNA, DAILY, INFO, REVIEW)", example = "REVIEW")
    private PostCategory category;

    @Schema(description = "첨부 이미지 파일 목록 (MultipartFile)")
    private List<MultipartFile> images;

    @Schema(description = "첨부 동영상 파일 목록 (MultipartFile)")
    private List<MultipartFile> videos;

    @Schema(description = "리뷰 별점 (1~5 사이 정수, 리뷰 카테고리일 경우 필수)", example = "5")
    private Integer rating;

    @Schema(description = "연관 혜택 파트너(Friends) ID", example = "10")
    private Long friendsId;

    @Translate
    @Schema(description = "커뮤니티 동시 등록 여부", example = "true")
    @JsonProperty("isShared")
    private Boolean shared;

    @Schema(description = "기존 게시글 이미지")
    private List<String> keepImageUrls;

    @Schema(description = "기존 게시글 동영상")
    private List<String> keepVideoUrls;

    @Schema(description = "선택된 리뷰 키워드 목록", example = "['taste', 'kind']")
    private List<String> selectedKeywords;

    @Schema(description = "연관 루트 ID")
    private Long routeId;

    @Schema(description = "연관 메이트 ID")
    private Long mateId;

    @Schema(description = "태그")
    private String tags;
}
