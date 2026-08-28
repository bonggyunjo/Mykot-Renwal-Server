package com.mrpd.server.domain.expert.dto.request;

import com.mrpd.server.domain.expert.entity.Specialty;
import com.mrpd.server.domain.expert.entity.Visibility;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

/** 전문가 정보 수정을 위한 요청 DTO */
@Schema(description = "전문가 정보 수정 요청")
@Getter
@Setter
@Builder
public class UpdateExpertRequest {

    @Translate
    @Schema(description = "이름/상호명", example = "김변호사 법률사무소")
    private String name;

    @Schema(description = "이메일 주소", example = "expert@example.com")
    private String email;

    @Schema(description = "전화번호", example = "010-1234-5678")
    private String phone;

    @Schema(description = "웹사이트 주소", example = "https://example.com")
    private String website;

    @Translate
    @Schema(description = "소재 지역", example = "서울")
    private String city;

    @Translate
    @Schema(description = "소개/경력 내용", example = "10년 이상의 법률 상담 경력을 보유하고 있습니다.")
    private String bio;

    @Translate
    @Schema(description = "영업 시간", example = "월-금 09:00-18:00")
    private String hours;

    @Schema(description = "시간대 정보", example = "Asia/Seoul")
    private String timezone;

    @Schema(description = "증명 서류 이미지 파일 목록")
    private List<MultipartFile> documentImages;

    @Schema(description = "서비스 가능 지역대", example = "서울, 경기")
    private String region;

    @Schema(description = "미팅 방식", example = "온라인, 오프라인")
    private String meet;

    @Translate
    @Schema(description = "취소/환불/유의사항 정책", example = "예약 후 24시간 이내 취소 시 전액 환불")
    private String policy;

    @Schema(
            description = "공개 여부 설정",
            example = "PUBLIC",
            allowableValues = {"PUBLIC", "UNLISTED", "PRIVATE"})
    private Visibility visibility;

    @Schema(
            description = "전문 분야",
            example = "LAWYER",
            allowableValues = {
                "ADMINISTRATIVE",
                "LABOL_ATTORNEY",
                "LAWYER",
                "TAX_ACCOUNTING",
                "CONSULTING",
                "INTERPERTATION"
            })
    private Specialty specialty;
}
