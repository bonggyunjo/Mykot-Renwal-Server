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
            String introduction,
            RegistrationType registrationType,
            boolean isDraft) {
        this.title = title;
        this.duration = duration;
        this.transportation = transportation;
        this.estimatedBudget = estimatedBudget;
        this.introduction = introduction;
        this.registrationType = registrationType;
        this.isDraft = isDraft;
    }

    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RouteLike> routeLikes = new ArrayList<>();

    public long getActiveLikeCount() {
        return routeLikes.stream().filter(RouteLike::isActive).count();
    }

    public List<String> getAllImagePaths() {
        List<String> paths = new ArrayList<>();

        if (this.coverImagePath != null) {
            paths.add(this.coverImagePath);
        }
        if (this.routeItems != null) {
            for (RouteItem item : this.routeItems) {
                if (item.getImages() != null) {
                    item.getImages().forEach(img -> paths.add(img.getImagePath()));
                }
            }
        }

        return paths;
    }

    public List<String> getHoverImagePaths() {
        List<String> paths = new ArrayList<>();
        List<String> itemImages = new ArrayList<>();

        if (this.coverImagePath != null) {
            paths.add(this.coverImagePath);
        }

        if (this.routeItems != null) {
            for (RouteItem item : this.routeItems) {
                if (item.getImages() != null && !item.getImages().isEmpty()) {
                    String firstImg = item.getImages().get(0).getImagePath();
                    if (!itemImages.contains(firstImg)) {
                        itemImages.add(firstImg);
                    }
                }
            }
        }

        if (itemImages.size() < 4 && this.routeItems != null) {
            for (RouteItem item : this.routeItems) {
                if (item.getImages() != null && item.getImages().size() > 1) {
                    for (int i = 1; i < item.getImages().size(); i++) {
                        String subImg = item.getImages().get(i).getImagePath();
                        if (!itemImages.contains(subImg)) {
                            itemImages.add(subImg);
                        }
                        if (itemImages.size() >= 4) {
                            break;
                        }
                    }
                }
                if (itemImages.size() >= 4) {
                    break;
                }
            }
        }

        if (itemImages.size() >= 4) {
            return itemImages.subList(0, 4);
        }

        if (this.coverImagePath != null) {
            paths.add(this.coverImagePath);
        }
        for (String img : itemImages) {
            if (!paths.contains(img)) {
                paths.add(img);
            }
        }

        return paths;
    }

    @Enumerated(EnumType.STRING)
    private RegistrationType registrationType;

    @Getter
    @RequiredArgsConstructor
    public enum RegistrationType {
        NORMAL("서포터즈 등록"),
        EVENT("이벤트 참여");

        private final String description;
    }

    @Column(nullable = false)
    @Builder.Default
    private boolean isDraft = false;
}
