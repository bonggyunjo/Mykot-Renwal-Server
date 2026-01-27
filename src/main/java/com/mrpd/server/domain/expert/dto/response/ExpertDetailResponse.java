package com.mrpd.server.domain.expert.dto.response;

import com.mrpd.server.domain.expert.entity.Specialty;
import com.mrpd.server.domain.expert.entity.Visibility;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/** 전문가 상세 정보를 반환하는 DTO */
@Translate
@Schema(description = "전문가 상세 정보 응답")
@Data
@Builder
public class ExpertDetailResponse {

    @Schema(description = "전문가 ID", example = "1")
    private Long id;

    @Schema(description = "이름/상호명", example = "김변호사 법률사무소")
    private String name;

    @Schema(description = "이메일 주소", example = "expert@example.com")
    private String email;

    @Schema(description = "전화번호", example = "010-1234-5678")
    private String phone;

    @Schema(description = "웹사이트 주소", example = "https://example.com")
    private String website;

    @Schema(description = "소재 지역", example = "서울")
    private String city;

    @Schema(description = "소개/경력 내용", example = "10년 이상의 법률 상담 경력을 보유하고 있습니다.")
    private String bio;

    @Schema(description = "영업 시간", example = "월-금 09:00-18:00")
    private String hours;

    @Schema(description = "시간대 정보", example = "Asia/Seoul")
    private String timezone;

    @Schema(description = "증명 서류 이미지 URL 목록", example = "[\"https://cdn.example.com/proof1.png\"]")
    private List<String> documentImages;

    @Schema(description = "서비스 가능 지역대", example = "서울, 경기")
    private String region;

    @Schema(description = "미팅 방식", example = "온라인, 오프라인")
    private String meet;

    @Schema(description = "취소/환불/유의사항 정책", example = "예약 후 24시간 이내 취소 시 전액 환불")
    private String policy;

    @Schema(description = "심사/승인 상태", example = "PENDING")
    private Status status;

    @Schema(description = "공개 여부", example = "PUBLIC")
    private Visibility visibility;

    @Schema(description = "전문 분야", example = "LAWYER")
    private Specialty specialty;

    @Schema(description = "생성 일시", example = "2024-01-01T00:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "수정 일시", example = "2024-01-02T12:00:00")
    private LocalDateTime modifiedAt;
}
