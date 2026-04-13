package com.mrpd.server.domain.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "사용자 공개 프로필 응답 DTO")
public class UserPublicProfileResponse {

    @Schema(description = "닉네임 (없으면 이름 반환)", example = "개발왕")
    private String nickname;

    @Schema(
            description = "프로필 이미지 전체 URL",
            example = "http://localhost:8090/api/v1/files/user/profile/user.jpg")
    private String profileImageUrl;
}
