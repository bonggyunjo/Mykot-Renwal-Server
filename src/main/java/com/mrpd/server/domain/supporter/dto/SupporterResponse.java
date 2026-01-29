package com.mrpd.server.domain.supporter.dto;

import com.mrpd.server.global.Status;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Translate
@Getter
@Setter
@Schema(description = "서포터즈 지원 상세 응답 데이터")
public class SupporterResponse {

    @Schema(description = "지원서 고유 ID", example = "1")
    private Long id;

    @Schema(description = "지원자 성명", example = "홍길동")
    private String name;

    @Schema(description = "성별", example = "MALE")
    private String gender;

    @Schema(description = "대학교명", example = "한국대학교")
    private String university;

    @Schema(description = "전공", example = "컴퓨터공학과")
    private String major;

    @Schema(description = "이메일 주소", example = "user@example.com")
    private String email;

    @Schema(description = "연락처", example = "010-1234-5678")
    private String phoneNumber;

    @Schema(description = "국적", example = "대한민국")
    private String nationality;

    @Schema(description = "비자 종류", example = "D-2")
    private String visaType;

    @Schema(description = "오프라인 역량 목록", example = "[\"통역\", \"행사지원\"]")
    private List<String> offlineSkills;

    @Schema(description = "온라인/SNS 역량 목록", example = "[\"영상편집\", \"카드뉴스 제작\"]")
    private List<String> onlineSkills;

    @Schema(description = "운영 중인 SNS 채널", example = "[\"Instagram\", \"TikTok\"]")
    private List<String> snsChannels;

    @Schema(description = "대표 SNS URL", example = "https://instagram.com/my_id")
    private String snsUrl;

    @Schema(description = "SNS 팔로워 수", example = "1500")
    private String followerCount;

    @Schema(description = "지원 동기 및 포부", example = "한국 문화를 알리는 서포터즈 활동에 기여하고 싶습니다.")
    private String motivation;

    @Schema(description = "심사 상태 (PENDING, APPROVED, REJECTED)", example = "PENDING")
    private Status status;

    @Schema(description = "관리자 심사평/코멘트", example = "언어 능력이 우수하여 행사 지원에 적합해 보임.")
    private String adminComment;

    @Schema(description = "지원 일시", example = "2026-01-19T14:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "공식 서포터즈 임명 여부", example = "false")
    private boolean isOfficialSupporter;

    @Schema(description = "관심 카테고리 상세 목록")
    private List<CategoryDto> categories;

    @Getter
    @Setter
    @Schema(description = "카테고리 요약 정보")
    public static class CategoryDto {
        @Schema(description = "카테고리 ID", example = "1")
        private Long id;

        @Schema(description = "카테고리명", example = "맛집/카페")
        private String name;

        @Schema(description = "카테고리 아이콘 이미지 URL", example = "https://api.mykot.com/icons/food.png")
        private String icon;

        @Schema(description = "카테고리 코드", example = "FOOD")
        private String code;
    }
}
