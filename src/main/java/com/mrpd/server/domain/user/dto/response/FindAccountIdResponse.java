package com.mrpd.server.domain.user.dto.response;

import lombok.Builder;
import lombok.Getter;

/**
 * 아이디 찾기 응답 DTO
 * 찾은 아이디를 반환합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Getter
@Builder
public class FindAccountIdResponse {

    /** 찾은 아이디 */
    private String accountId;
}

