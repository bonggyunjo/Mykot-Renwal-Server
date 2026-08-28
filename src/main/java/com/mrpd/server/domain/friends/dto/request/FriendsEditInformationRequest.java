package com.mrpd.server.domain.friends.dto.request;

import com.mrpd.server.global.annotation.Translate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FriendsEditInformationRequest {
    @NotNull(message = "대상 매장 ID는 필수입니다.")
    private Long friendsId;

    @Translate
    @NotBlank(message = "수정 요청 내용을 입력해주세요.")
    private String content;
}
