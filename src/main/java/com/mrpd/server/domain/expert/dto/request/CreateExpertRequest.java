package com.mrpd.server.domain.expert.dto.request;

import com.mrpd.server.domain.expert.entity.Specialty;
import com.mrpd.server.domain.expert.entity.Visibility;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

/**
 * 전문가 정보 생성을 위한 요청 DTO 새로운 전문가 등록 시 필요한 모든 정보를 담습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Schema(description = "전문가 정보 생성 요청")
@Getter
@Setter
@Builder
public class CreateExpertRequest {

    /** 이름/상호명 */
    @Translate
    @Schema(description = "이름/상호명", example = "김변호사 법률사무소", required = true)
    @NotBlank(message = "이름/상호명은 필수입니다.")
    private String name;

    /** 이메일 주소 */
    @Schema(description = "이메일 주소", example = "expert@example.com", required = true)
    @NotBlank(message = "이메일은 필수입니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String email;

    /** 전화번호 */
    @Schema(description = "전화번호", example = "010-1234-5678", required = true)
    @NotBlank(message = "전화번호는 필수입니다.")
    private String phone;

    /** 웹사이트 주소 */
    @Schema(description = "웹사이트 주소", example = "https://example.com")
    private String website;

    /** 소재 지역 */
    @Translate
    @Schema(description = "소재 지역", example = "서울", required = true)
    @NotBlank(message = "소재 지역은 필수입니다.")
    private String city;

    /** 소개/경력 내용 */
    @Translate
    @Schema(description = "소개/경력 내용", example = "10년 이상의 법률 상담 경력을 보유하고 있습니다.", required = true)
    @NotBlank(message = "소개/경력 내용은 필수입니다.")
    private String bio;

    /** 영업 시간 */
    @Schema(description = "영업 시간", example = "월-금 09:00-18:00", required = true)
    @NotBlank(message = "영업 시간은 필수입니다.")
    private String hours;

    /** 시간대 정보 */
    @Schema(description = "시간대 정보", example = "Asia/Seoul", required = true)
    @NotBlank(message = "시간대 정보는 필수입니다.")
    private String timezone;

    /** 증명 서류 이미지 목록 */
    @Schema(description = "증명 서류 이미지 파일 목록")
    private List<MultipartFile> documentImages;

    /** 서비스 가능 지역대 */
    @Schema(description = "서비스 가능 지역대", example = "서울, 경기", required = true)
    @NotBlank(message = "서비스 가능 지역대는 필수입니다.")
    private String region;

    /** 미팅 방식 (온라인/오프라인 등) */
    @Translate
    @Schema(description = "미팅 방식", example = "온라인, 오프라인", required = true)
    @NotBlank(message = "미팅 방식은 필수입니다.")
    private String meet;

    /** 취소/환불/유의사항 정책 */
    @Translate
    @Schema(description = "취소/환불/유의사항 정책", example = "예약 후 24시간 이내 취소 시 전액 환불", required = true)
    @NotBlank(message = "취소/환불/유의사항 정책은 필수입니다.")
    private String policy;

    /** 공개 여부 설정 */
    @Schema(
            description = "공개 여부 설정",
            example = "PUBLIC",
            allowableValues = {"PUBLIC", "UNLISTED", "PRIVATE"},
            required = true)
    @NotNull(message = "공개 여부 설정은 필수입니다.")
    private Visibility visibility;

    /** 전문 분야 */
    @Schema(
            description = "전문 분야",
            example = "LAWYER",
            required = true,
            allowableValues = {
                "ADMINISTRATIVE",
                "LABOL_ATTORNEY",
                "LAWYER",
                "TAX_ACCOUNTING",
                "CONSULTING",
                "INTERPERTATION"
            })
    @NotNull(message = "전문 분야는 필수입니다.")
    private Specialty specialty;
}
