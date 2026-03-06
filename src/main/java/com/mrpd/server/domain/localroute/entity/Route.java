package com.mrpd.server.domain.localroute.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;

@Entity
@Setter
@Getter
@SuperBuilder
@Table(name = "route")
@NoArgsConstructor
@Slf4j
public class Route extends BaseEntity {
    /** 코스 제목 */
    @Column(nullable = false)
    private String title;

    /** 대표 이미지 경로 */
    private String coverImagePath;

    /** 코스 작성자 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /** 소요 시간 (예: 반나절, 하루종일) */
    private String duration;

    /** 주요 이동 수단 */
    @Enumerated(EnumType.STRING)
    private Transportation transportation;

    @Getter
    @RequiredArgsConstructor
    public enum Transportation {
        WALK,
        CAR,
        PUBLIC_TRANSPORTATION,
        BICYCLE,
        ALL
    }

    /** 예상 비용 (1인당) */
    private Integer estimatedBudget;

    /** 코스 전체 소개 */
    @Column(columnDefinition = "TEXT")
    private String introduction;

    /** 상세 일정 목록 (방문 순서대로 정렬) */
    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequence ASC")
    private List<RouteItem> routeItems;

    /** 테마 및 태그 목록 */
    @Builder.Default
    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RouteTag> routeTags = new ArrayList<>();

    /** 테마 Enum */
    @Getter
    @RequiredArgsConstructor
    public enum RouteTheme {
        MOUNTAIN("산/등산"),
        SEA("바다/해변"),
        FOREST("강/호수/숲"),
        CULTURE("영화/K-컬처"),
        HISTORY("역사/템플스테이"),
        ART("예술/박물관"),
        HEALING("힐링/휴식"),
        CAFE("카페투어"),
        FOOD("로컬맛집"),
        NIGHT("야경/밤문화");

        private final String description;
    }

    @Entity
    @Getter
    @Setter
    @NoArgsConstructor
    @Table(name = "route_tag")
    public static class RouteTag {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "route_id")
        private Route route;

        @Enumerated(EnumType.STRING)
        private RouteTheme theme;

        @Column(length = 50)
        private String tagName;

        @Builder
        public RouteTag(Route route, RouteTheme theme, String tagName) {
            this.route = route;
            this.theme = theme;
            this.tagName = tagName;
        }
    }

    public void addRouteTag(RouteTag tag) {
        if (this.routeTags == null) {
            this.routeTags = new ArrayList<>();
        }
        this.routeTags.add(tag);
        tag.setRoute(this);
    }

    public void updateInfo(
            String title,
            String duration,
            Transportation transportation,
            Integer estimatedBudget,
            String introduction) {
        this.title = title;
        this.duration = duration;
        this.transportation = transportation;
        this.estimatedBudget = estimatedBudget;
        this.introduction = introduction;
    }

    @Enumerated(EnumType.STRING)
    private Companion targetCompanion;

    @Enumerated(EnumType.STRING)
    private TravelType targetType;

    @Enumerated(EnumType.STRING)
    private TravelStay targetStay;

    @Enumerated(EnumType.STRING)
    private TravelPriority targetPriority;

    @Getter
    @RequiredArgsConstructor
    public enum Companion {
        SOLO("혼자"),
        COUPLE("커플"),
        FAMILY("가족"),
        FRIENDS("친구");
        private final String description;
    }

    @Getter
    @RequiredArgsConstructor
    public enum TravelType {
        FIRST("첫방문"),
        REPEAT("재방문"),
        ;
        private final String description;
    }

    @Getter
    @RequiredArgsConstructor
    public enum TravelStay {
        SHORT("1-2시간"),
        MID("3-5시간"),
        LONG("6시간"),
        HALF("반나절"),
        FULL("종일");
        private final String description;
    }

    @Getter
    @RequiredArgsConstructor
    public enum TravelPriority {
        PHOTO("인생샷"),
        LOCAL("로컬맛집"),
        RELAX("휴식/힐링"),
        EASY("편안한이동"),
        TIME("시간절약"),
        LANG("언어/소통");
        private final String description;
    }

    public void updateTargetStayFromDuration() {
        if (this.duration == null || this.duration.isEmpty()) return;

        if (duration.contains("반나절")) {
            this.targetStay = TravelStay.HALF;
            return;
        }
        if (duration.contains("종일") || duration.contains("하루")) {
            this.targetStay = TravelStay.FULL;
            return;
        }

        try {
            String numericStr = duration.replaceAll("[^0-9.]", "");
            if (!numericStr.isEmpty()) {
                double hours = Double.parseDouble(numericStr);

                if (hours <= 2) {
                    this.targetStay = TravelStay.SHORT;
                } else if (hours <= 5) {
                    this.targetStay = TravelStay.MID;
                } else if (hours < 9) {
                    this.targetStay = TravelStay.LONG;
                } else {
                    this.targetStay = TravelStay.FULL;
                }
            }
        } catch (NumberFormatException e) {
            log.warn("소요 시간 숫자 변환 실패: {}", duration);
        }
    }
}
