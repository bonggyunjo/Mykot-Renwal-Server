package com.mrpd.server.domain.user.dto.response;

import com.mrpd.server.domain.user.entity.Role;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 사용자 상세 정보를 반환하는 DTO
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
@Builder
public class UserDetailResponse {

    /** 사용자 ID */
    private Long id;

    /** 로그인 아이디 */
    private String accountId;

    /** 이메일 주소 */
    private String email;

    /** 닉네임 */
    private String nickname;

    /** 이름 */
    private String name;

    /** 전화번호 */
    private String phone;

    /** 프로필 이미지 경로 */
    private String profile;

    /** 사용자 역할 */
    private Role role;

    /** 소셜 로그인 제공자 */
    private String ssoProvider;

    /** 생성 일시 */
    private LocalDateTime createdAt;

    /** 수정 일시 */
    private LocalDateTime modifiedAt;

    /** 언어 필드 */
    private String language;

    /** 총 누적 이용 시간 (초 단위 또는 포맷팅된 문자열) */
    private Long totalStayDuration;
}

