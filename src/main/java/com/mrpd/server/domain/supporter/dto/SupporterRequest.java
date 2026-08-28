package com.mrpd.server.domain.supporter.dto;

import com.mrpd.server.global.Status;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "로컬메이트(서포터즈/전문가) 등록 신청 요청 데이터")
public class SupporterRequest {

    @Schema(description = "파트너 유형 (STUDENT: 대학생 서포터즈, EXPERT: 전문가 파트너)", example = "STUDENT")
    @NotBlank(message = "파트너 유형 선택은 필수입니다.")
    private String partnerType;

    @Translate
    @Schema(description = "성명", example = "홍길동")
    @NotBlank(message = "성명은 필수 입력 값입니다.")
    private String name;

    @Schema(description = "연락처", example = "010-1234-5678")
    @NotBlank(message = "연락처는 필수 입력 값입니다.")
    private String phoneNumber;

    /** 대학생 서포터즈 전용 필드 */
    @Translate
    @Schema(description = "대학교명 (대학생 전용)", example = "한국대학교")
    private String university;

    /** 전문가 파트너 전용 필드 */
    @Translate
    @Schema(description = "직업/전문분야 (전문가 전용)", example = "전문 통역사")
    private String jobTitle;

    @Schema(description = "희망 서비스 요금", example = "50000")
    private Long serviceRate;

    @Schema(description = "요금 단위 (hour: 시간당, day: 일당)", example = "hour")
    private String rateType;

    @Translate
    @Schema(description = "은행명", example = "국민은행")
    private String bankName;

    @Schema(description = "계좌번호", example = "123-456-7890")
    private String accountNumber;

    @Translate
    @Schema(description = "예금주", example = "홍길동")
    private String accountHolder;

    /** 공통 상세 정보 */
    @Schema(description = "사용 가능 언어 목록 (중복 가능)")
    private List<LanguageDto> languages;

    @Schema(description = "활동 분야(카테고리) ID 목록 (중복 허용)", example = "[1, 2, 5]")
    @NotNull(message = "최소 하나 이상의 전문 분야를 선택해야 합니다.")
    private List<Long> categoryIds;

    @Translate
    @Schema(description = "자기소개 및 상세 프로필", example = "안녕하세요, 한국 문화 가이드를 전문으로 하는 홍길동입니다.")
    @NotBlank(message = "자기소개는 필수 입력 값입니다.")
    private String introduction;

    @Translate
    @Schema(description = "경력 사항", example = "3년")
    private String experience;

    @Translate
    @Schema(
            description = "3줄 요악 소개",
            example = "8시간 이용시 추가 요금 있습니다. 상세하게 안내해드립니다. 매번 최선을 다해 안내해드리겠습니다.")
    private String shortIntro; // 3줄 요약 소개 (HTML UI 반영용)

    @Getter
    @Setter
    public static class LanguageDto {
        @Schema(description = "언어 코드", example = "en")
        private String languageCode;

        @Schema(description = "숙련도 레벨", example = "원어민 수준")
        private String level;
    }

    @Schema(description = "운전 가능 여부", example = "true")
    private boolean drivingAvailable;

    @Schema(description = "sns 링크", example = "instagram.com")
    private List<String> sns;

    @Schema(description = "주 활동지역", example = "해운대구")
    private String location;

    @Translate
    @Schema(description = "자격증 및 어학시험 목록")
    private List<CertificationDto> certifications;

    @Translate
    @Getter
    @Setter
    public static class CertificationDto {
        @Schema(description = "구분 (LICENSE, LANGUAGE)", example = "LICENSE")
        private String type;

        @Schema(description = "명칭", example = "관광통역안내사")
        private String name;

        @Schema(description = "점수/급수", example = "합격")
        private String score;

        @Schema(description = "취득일자", example = "2026-04")
        private String date;

        @Schema(description = "발급기관", example = "한국산업인력공단")
        private String issuer;

        @Schema(description = "자격증번호", example = "20-40-123456")
        private String certNo;
    }

    @Schema(description = "요일별 상세 활동 가능 시간 설정")
    private List<ScheduleDto> availableSchedules;

    @Getter
    @Setter
    public static class ScheduleDto {
        @Schema(description = "요일 (MON, TUE, WED, THU, FRI, SAT, SUN)", example = "MON")
        private String day;

        @Schema(description = "활성화된 세션 (MORNING, AFTERNOON, NIGHT)", example = "[\"AFTERNOON\"]")
        private List<String> sessions;

        @Schema(description = "시작 시간", example = "09:00")
        private String startTime;

        @Schema(description = "종료 시간", example = "18:00")
        private String endTime;
    }

    @Schema(description = "외국인 관광객 서비스 제공 여부 (무료 지원 동의)", example = "true")
    private boolean foreignServiceAvailable;

    @Schema(description = "추가 옵션")
    private List<AdditionalOptionDto> additionalOptions;

    @Getter
    @Setter
    public static class AdditionalOptionDto {
        private String name;
        private Long price;
    }

    private Status status;
}
