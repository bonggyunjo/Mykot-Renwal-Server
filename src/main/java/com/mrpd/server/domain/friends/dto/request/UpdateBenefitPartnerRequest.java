package com.mrpd.server.domain.friends.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mrpd.server.domain.friends.entity.PartnerCategory;
import com.mrpd.server.global.annotation.Translate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "혜택 파트너 정보 수정 요청 데이터")
@Getter
@Setter
public class UpdateBenefitPartnerRequest {

    @Translate
    @Schema(description = "상호명", example = "마이콧 식당 창원점")
    private String businessName;

    @Translate
    @Schema(description = "가게 한 줄 소개", example = "창원 할랄 맛집")
    private String storeTagline;

    @Translate
    @Schema(description = "가게 소개", example = "창원 최고의 할랄 푸드 전문점입니다.")
    private String storeIntroduction;

    @Schema(description = "카테고리 (RESTAURANT, CAFE, MART, SALON, ETC)", example = "RESTAURANT")
    private PartnerCategory category;

    @Schema(description = "사업자등록번호", example = "123-45-67890")
    private String businessNumber;

    @Schema(description = "삭제할 사업자 인증 이미지 ID 목록")
    private List<Long> deletedLicenseIds;

    @Schema(description = "우편번호", example = "50999")
    private String zipCode;

    @Schema(description = "도로명 주소", example = "사화로 123")
    private String roadAddress;

    @Schema(description = "상세 주소", example = "2층 201호")
    private String detailAddress;

    @Schema(description = "연락처", example = "010-1234-5678")
    private String contactNumber;

    @Translate
    @Schema(description = "영업시간 정보")
    private List<BusinessHourRequest> businessHours;

    @Data
    public static class BusinessHourRequest {
        @Schema(description = "요일", example = "MON")
        private String dayOfWeek;

        @Schema(description = "오픈 시간", example = "09:00")
        private String openTime;

        @Schema(description = "마감 시간", example = "22:00")
        private String closeTime;

        @Schema(description = "휴무 여부", example = "false")
        @JsonProperty("isClosed")
        private boolean closed;
    }

    @Schema(description = "브레이크 타임", example = "15:00 ~ 17:00")
    private String breakTime;

    @Schema(description = "휴무일", example = "매주 일요일")
    private String offDays;

    @Translate
    @Schema(description = "지하철 정보", example = "창원역 1번 출구 도보 5분")
    private String subwayInfo;

    @Translate
    @Schema(description = "버스 정보", example = "10번, 20번 버스 창원시청 하차")
    private String busInfo;

    @Translate
    @Schema(description = "주차 정보", example = "건물 지하 주차장 이용 가능 (2시간 무료)")
    private String parkingInfo;

    @Translate
    @Schema(description = "제공 혜택 내용", example = "메인 메뉴 주문 시 음료수 1캔 무료 증정")
    private String benefit;

    @Translate    
    @Schema(description = "수정/추가할 메뉴 목록")
    private List<MenuRequest> menus;

    @Schema(description = "메인 사진 (파일명 또는 URL)", example = "store_main.jpg")
    private String photo;

    @Schema(description = "삭제할 기존 사진 ID 목록", example = "[10, 11, 12]")
    private List<Long> deletedPhotoIds;

    private Double latitude;
    private Double longitude;

    @Getter
    @Setter
    @Schema(description = "메뉴 수정/생성 요청 데이터")
    public static class MenuRequest {
        @Schema(description = "메뉴 ID (기존 메뉴 수정 시 필수, 새 메뉴 추가 시 null)", example = "1")
        private Long menuId;

    @Translate        
        @Schema(description = "메뉴 이름", example = "할랄 치킨 커리")
        private String menuName;

        @Schema(description = "가격", example = "15000")
        private Long price;
        
        @Translate
        @Schema(description = "메뉴 상세 설명", example = "신선한 할랄 닭고기와 인도 전통 향신료로 만든 커리")
        private String menuDescription;

        @Schema(description = "할랄 음식 여부", example = "true")
        @JsonProperty("isHalal")
        private boolean isHalal;

        @Schema(description = "비건 음식 여부", example = "false")
        @JsonProperty("isVegan")
        private boolean isVegan;

        @Schema(description = "맵기 단계 (0: 안매움 ~ 3: 아주매움)", example = "2")
        private int spicyLevel;

        @Schema(description = "기존 메뉴 사진 삭제 여부", example = "false")
        @JsonProperty("isPhotoDeleted")
        private boolean isPhotoDeleted;

        @Schema(description = "새로운 메뉴 사진 첨부 여부", example = "true")
        private boolean hasNewPhoto;

        @Schema(description = "대표 메뉴 여부", example = "true")
        @JsonProperty("isMain")
        private boolean isMain;

        @Schema(description = "대표 서비스", example = "true")
        @JsonProperty("mainService")
        private boolean mainService;

        public boolean isMainService() {
            return this.mainService;
        }
    }

    private boolean isPromoted;
}
