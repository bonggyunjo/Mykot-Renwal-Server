package com.mrpd.server.domain.post.dto.request;

import com.mrpd.server.domain.post.entity.PostCategory;
import com.mrpd.server.global.validation.NoProfanity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 게시글 생성 요청 DTO
 * 게시글 생성 및 수정 시 사용됩니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostRequest {

    @NotBlank(message = "제목은 필수 입력 값입니다.")
    @NoProfanity(message = "제목에 부적절한 단어가 포함되어 있습니다.")
    private String title;

    @NotBlank(message = "내용은 필수 입력 값입니다.")
    @NoProfanity(message = "내용에 부적절한 단어가 포함되어 있습니다.")
    private String content;

    private PostCategory category;

    private List<MultipartFile> images;
    private List<MultipartFile> videos;

    /** 리뷰 작성 시 필수 데이터 */
    private Integer rating;
    private Long friendsId;

    /** 커뮤니티 동시 등록 체크박스 값 */
    private boolean isShared;
}