package com.mrpd.server.domain.user.dto.response;

import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.Set;

import lombok.Builder;
import lombok.Getter;

/** 사용자 상세 정보를 반환하는 DTO */
@Translate
@Getter
@Builder
@Schema(description = "사용자 상세 정보 응답 데이터")
public class UserDetailResponse {

    @Schema(description = "사용자 고유 식별자(ID)", example = "1")
    private Long id;

    @Schema(description = "로그인 아이디", example = "mrpd123")
    private String accountId;

    @Schema(description = "이메일 주소", example = "user@example.com")
    private String email;

    @Schema(description = "닉네임", example = "마이콧매니아")
    private String nickname;

    @Schema(description = "사용자 실명", example = "홍길동")
    private String name;

    @Schema(description = "전화번호 (010-XXXX-XXXX 형식)", example = "010-1234-5678")
    private String phone;

    @Schema(description = "프로필 이미지 URL 경로", example = "https://api.mykot.com/profiles/user1.jpg")
    private String profile;

    @Schema(description = "사용자 권한 (USER, ADMIN 등)", example = "USER")
    private Set<Role> roles; // Role role -> Set<Role> roles로 변경

    @Schema(description = "소셜 로그인 제공자 (LOCAL, GOOGLE, KAKAO 등)", example = "LOCAL")
    private String ssoProvider;

    @Schema(description = "계정 생성 일시", example = "2026-01-19T14:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "마지막 정보 수정 일시", example = "2026-01-19T15:30:00")
    private LocalDateTime modifiedAt;

    @Schema(description = "사용자 설정 언어 (ko, en, zh-CN 등)", example = "ko")
    private String language;

    @Schema(description = "총 누적 이용 시간 (단위: 초)", example = "3600")
    private Long totalStayDuration;
}
