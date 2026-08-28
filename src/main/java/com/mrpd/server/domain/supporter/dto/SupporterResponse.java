package com.mrpd.server.domain.supporter.dto;

import com.mrpd.server.global.Status;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import lombok.*;


@Getter
@Setter
@Schema(description = "로컬메이트 신청 상세 응답 데이터")
public class SupporterResponse {

    @Schema(description = "지원서 고유 ID", example = "1")
    private Long id;

    @Schema(description = "작성자 유저 고유 ID", example = "8")
    private Long userId;

    @Schema(description = "파트너 유형", example = "EXPERT")
    private String partnerType;

    @Translate
    @Schema(description = "성명", example = "홍길동")
    private String name;

    @Translate(type = Translate.TranslationType.NICKNAME)
    @Schema(description = "닉네임", example = "홍길동")
    private String nickname;

    @Schema(description = "이메일 (사용자 계정)", example = "user@example.com")
    private String email;

    @Translate
    @Schema(description = "연락처", example = "010-1234-5678")
    private String phoneNumber;

    @Translate
    @Schema(description = "대학교 (대학생인 경우)")
    private String university;

    @Translate
    @Schema(description = "전공 (대학생인 경우)")
    private String major;

    @Translate
    @Schema(description = "직업/분야 (전문가인 경우)")
    private String jobTitle;

    @Translate
    @Schema(description = "자격증명 (전문가인 경우)")
    private String licenseName;

    @Schema(description = "서비스 요금")
    private Long serviceRate;

    @Schema(description = "요금 단위")
    private String rateType;

    @Schema(description = "계좌 정보 (은행명)")
    private String bankName;

    @Schema(description = "계좌 번호")
    private String accountNumber;

    @Schema(description = "예금주")
    private String accountHolder;

    @Schema(description = "사용 가능 언어 목록")
    private List<SupporterRequest.LanguageDto> languages;

    @Schema(description = "전문 분야(카테고리) 목록")
    private List<CategoryDto> categories;

    @Schema(description = "첨부 파일 목록 (다중 첨부된 PDF/이미지)")
    private List<AttachmentDto> attachments;

    @Translate
    @Schema(description = "자기소개")
    private String introduction;

    @Schema(description = "심사 상태", example = "PENDING")
    private Status status;

    @Translate
    @Schema(description = "관리자 심사평", example = "자격증 확인 완료.")
    private String adminComment;

    @Schema(description = "신청 일시")
    private Instant createdAt;

    @Getter
    @Setter
    public static class CategoryDto {
        private Long id;
        @Translate private String name;
        private String code;
        private String icon;
    }

    @Getter
    @Setter
    @Builder
    public static class AttachmentDto {
        @Schema(description = "파일 다운로드/조회 URL")
        private String fileUrl;

        @Schema(description = "원본파일명")
        private String fileName;

        @Schema(description = "파일 타입 (PROOF/LICENSE)")
        private String fileType;
    }

    @Translate
    @Schema(description = "운전 가능 여부")
    private boolean drivingAvailable;

    @Schema(description = "로컬메이트 프로필 이미지 사진")
    private String profileImageUrl;

    @Translate
    @Schema(description = "경력")
    private String experience;

    @Translate
    @Schema(description = "짧은 소개(상세)")
    private String shortIntro;

    @Schema(description = "리뷰 평균 평점", example = "4.5")
    private Double averageRating;

    @Schema(description = "리뷰 개수", example = "2")
    private Long reviewCount;

    @Schema(description = "sns 링크", example = "instagram.com")
    private List<String> sns;

    @Translate
    @Schema(description = "주 활동지역", example = "해운대구")
    private String location;

    @Schema(description = "메이트가 작성한 추천 루트 목록")
    private List<RouteDto> routes;

    @Getter
    @Setter
    @Builder
    public static class RouteDto {
        private Long id;
        @Translate private String title;

        @Schema(description = "루트 내부 이미지 URL 리스트 (최대 4장)")
        private List<String> imagePaths;
    }

    @Schema(description = "작성한 모든 루트들의 대표 이미지 리스트 (최대 4장)")
    private List<String> routeImagePaths;

    @Schema(description = "자격증 및 어학시험 목록")
    private List<CertificationResponse> certifications;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    public static class CertificationResponse {
        @Schema(description = "구분 (LICENSE, LANGUAGE)")
        private String type;

        @Translate
        @Schema(description = "명칭")
        private String name;

        @Translate
        @Schema(description = "점수/급수")
        private String score;

        @Schema(description = "취득일자")
        private String date;

        @Schema(description = "발급기관")
        private String issuer;

        @Schema(description = "자격증번호", example = "20-40-123456")
        private String certNo;
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LicenseMasterDto {
        @Schema(description = "자격증/시험 명칭", example = "관광통역안내사")
        private String name;

        @Schema(description = "발급 기관", example = "한국산업인력공단")
        private String issuer;

        @Schema(description = "구분 (LICENSE, LANGUAGE)", example = "LICENSE")
        private String type;

        private String certNo;
    }

    @Schema(description = "요일별 활동 가능 시간 목록")
    private List<ScheduleResponse> availableSchedules;

    @Getter
    @Setter
    @Builder
    public static class ScheduleResponse {
        private String day;
        private List<String> sessions;
        private java.time.LocalTime startTime;
        private java.time.LocalTime endTime;
    }

    @Schema(description = "외국인 관광객 서비스 제공 여부 (무료 지원 동의)", example = "true")
    private boolean foreignServiceAvailable;

    private List<AdditionalOptionDto> additionalOptions;

    @Getter
    @Setter
    @Builder
    public static class AdditionalOptionDto {
        @Translate private String name;
        private Long price;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SitemapDto {
        private Long id;
        private Instant createdAt;
    }

    @Schema(description = "현재 로그인한 사용자의 좋아요 여부", example = "true")
    private Boolean liked;

    @Schema(description = "메이트가 받은 총 좋아요 개수", example = "14")
    private Long likeCount;
}
