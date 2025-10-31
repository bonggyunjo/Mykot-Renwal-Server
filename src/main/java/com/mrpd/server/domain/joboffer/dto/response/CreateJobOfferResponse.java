package com.mrpd.server.domain.joboffer.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 구인 정보 생성 후 응답으로 반환하는 DTO
 * 생성된 구인 정보의 주요 필드만 포함합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Data
@Getter
@Setter
@Builder
public class CreateJobOfferResponse {

    /** 구인 정보 ID */
    private Long id;

    /** 구인 제목 */
    private String title;

    /** 구인 상세 내용 */
    private String content;

    /** 생성 일시 */
    private LocalDateTime created_at;
}
