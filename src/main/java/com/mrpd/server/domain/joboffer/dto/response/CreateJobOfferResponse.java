package com.mrpd.server.domain.joboffer.dto.response;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * 구인 정보 생성 후 응답으로 반환하는 DTO 생성된 구인 정보의 주요 필드만 포함합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "구인 정보 생성 응답")
@Data
@Getter
@Setter
@Builder
public class CreateJobOfferResponse {

    /** 구인 정보 ID */
    @Schema(description = "구인 정보 ID", example = "1")
    private Long id;

    /** 구인 제목 */
    @Translate
    @Schema(description = "구인 제목", example = "백엔드 개발자 채용")
    private String title;

    /** 구인 상세 내용 */
    @Translate
    @Schema(description = "구인 상세 내용", example = "3년 이상의 백엔드 개발 경력을 보유한 개발자를 채용합니다.")
    private String content;

    /** 생성 일시 */
    @Schema(description = "생성 일시", example = "2024-01-01T00:00:00")
    private Instant created_at;
}
