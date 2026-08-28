package com.mrpd.server.domain.expert.dto.response;

import com.mrpd.server.domain.expert.entity.Specialty;
import com.mrpd.server.domain.expert.entity.Visibility;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/**
 * 전문가 정보 생성 후 응답으로 반환하는 DTO 생성된 전문가 정보의 주요 필드를 포함합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Translate
@Schema(description = "전문가 정보 생성 응답")
@Data
@Builder
public class CreateExpertResponse {

    /** 전문가 ID */
    @Schema(description = "전문가 ID", example = "1")
    private Long id;

    /** 이름/상호명 */
    @Translate
    @Schema(description = "이름/상호명", example = "김변호사 법률사무소")
    private String name;

    /** 이메일 주소 */
    @Schema(description = "이메일 주소", example = "expert@example.com")
    private String email;

    /** 전화번호 */
    @Schema(description = "전화번호", example = "010-1234-5678")
    private String phone;

    /** 소재 지역 */
    @Schema(description = "소재 지역", example = "서울")
    private String city;

    /** 전문 분야 */
    @Translate
    @Schema(description = "전문 분야", example = "LAWYER")
    private Specialty specialty;

    /** 심사/승인 상태 */
    @Schema(description = "심사/승인 상태", example = "PENDING")
    private Status status;

    /** 공개 여부 설정 */
    @Schema(description = "공개 여부 설정", example = "PUBLIC")
    private Visibility visibility;

    /** 증명 서류 이미지 목록 */
    @Schema(description = "증명 서류 이미지 URL 목록", example = "[\"https://cdn.example.com/proof1.png\"]")
    private List<String> documentImages;

    /** 생성 일시 */
    @Schema(description = "생성 일시", example = "2024-01-01T00:00:00")
    private Instant createdAt;
}
