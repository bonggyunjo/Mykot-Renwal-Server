package com.mrpd.server.domain.user.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Translate
@Getter
@Setter
@Builder
@Schema(description = "회원가입 성공 응답 데이터")
public class UserCreateResponse {

    @Schema(description = "생성된 사용자 계정 아이디", example = "mrpd123")
    private String accountId;

    @Schema(description = "사용자 닉네임", example = "마이콧매니아")
    private String nickname;

    @Schema(description = "사용자 실명", example = "홍길동")
    private String name;
}
