package com.mrpd.server.domain.supporter.dto;

import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Translate
@Getter
@Setter
@Schema(description = "서포터즈 지원 신청 요청 데이터")
public class SupporterRequest {

    /** 기본 인적 사항 */
    @Schema(description = "성명", example = "홍길동")
    @NotBlank(message = "성명은 필수 입력 값입니다.")
    private String name;

    @Schema(description = "생년월일 (YYYY-MM-DD)", example = "2000-01-01")
    @NotBlank(message = "생년월일은 필수 입력 값입니다.")
    private String birthDate;

    @Schema(description = "성별 (MALE, FEMALE)", example = "MALE")
    @NotBlank(message = "성별은 필수 입력 값입니다.")
    private String gender;

    @Schema(description = "대학교명", example = "한국대학교")
    @NotBlank(message = "대학교명은 필수 입력 값입니다.")
    private String university;

    @Schema(description = "전공", example = "컴퓨터공학과")
    @NotBlank(message = "전공은 필수 입력 값입니다.")
    private String major;

    @Schema(description = "거주 주소", example = "서울특별시 강남구 ...")
    @NotBlank(message = "주소는 필수 입력 값입니다.")
    private String address;

    @Schema(description = "연락처", example = "010-1234-5678")
    @NotBlank(message = "연락처는 필수 입력 값입니다.")
    private String phoneNumber;

    @Schema(description = "이메일 주소", example = "user@example.com")
    @NotBlank(message = "이메일은 필수 입력 값입니다.")
    private String email;

    /** 언어 및 체류 */
    @Schema(description = "국적", example = "대한민국")
    @NotBlank(message = "국적은 필수 입력 값입니다.")
    private String nationality;

    @Schema(description = "비자 종류", example = "D-2")
    @NotBlank(message = "비자 종류는 필수 입력 값입니다.")
    private String visaType;

    @Schema(description = "의사소통 능력 수준", example = "상")
    @NotBlank(message = "의사소통 능력은 필수 입력 값입니다.")
    private String communicationAbility;

    @Schema(description = "TOPIK 점수/급수", example = "5급")
    private String topikScore;

    /** 역량 (중복 선택 가능하므로 List) */
    @Schema(description = "오프라인 역량 목록", example = "[\"통역\", \"행사지원\"]")
    private List<String> offlineSkills;

    @Schema(description = "온라인/SNS 역량 목록", example = "[\"영상편집\", \"카드뉴스 제작\"]")
    private List<String> onlineSkills;

    @Schema(description = "운영 중인 SNS 채널", example = "[\"Instagram\", \"TikTok\"]")
    private List<String> snsChannels;

    @Schema(description = "SNS 팔로워 수", example = "1500")
    private String followerCount;

    @Schema(description = "관련 아르바이트 경험", example = "카페 서빙 6개월, 통역 알바 3회")
    private String partTimeExperience;

    @Schema(description = "대표 SNS URL", example = "https://instagram.com/my_id")
    private String snsUrl;

    /** 지원 동기 */
    @Schema(description = "지원 동기 및 포부", example = "한국 문화를 알리는 서포터즈 활동에 기여하고 싶습니다.")
    @NotBlank(message = "지원 동기는 필수 입력 값입니다.")
    private String motivation;

    /** 지원자가 서포터즈 신청을 체크했는지 여부 */
    @Schema(description = "서포터즈 신청 체크 여부", example = "true")
    private Boolean isApplyingForSupporter;

    @Schema(description = "관심 카테고리 ID 목록", example = "[1, 2, 5]")
    private List<Long> categoryIds;
}
