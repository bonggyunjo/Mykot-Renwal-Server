package com.mrpd.server.domain.search.entity;

import com.mrpd.server.domain.friends.entity.BenefitPartner;
import com.mrpd.server.domain.friends.entity.PartnerMenu;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.entity.RouteItem;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.entity.PostCategory;
import com.mrpd.server.domain.supporter.entity.Supporter;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(name = "integrated_search")
public class IntegratedSearch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long targetId;

    private String targetType;

    @Column(columnDefinition = "TEXT")
    private String searchText;

    @Column(name = "domain_type", nullable = false, length = 20)
    private String domainType;

    @Column(name = "domain_id", nullable = false)
    private Long domainId;

    @Column(columnDefinition = "VARCHAR(255)")
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String tags;

    private LocalDateTime createdAt;

    private String imageUrl;

    public static IntegratedSearch from(Post post) {
        String titleSample =
                post.getContent() != null && post.getContent().length() > 30
                        ? post.getContent().substring(0, 30) + "..."
                        : post.getContent();

        String combinedTags =
                (post.getCategory() != null ? post.getCategory().getName() : "")
                        + " "
                        + (post.getTags() != null ? post.getTags() : "");

        return IntegratedSearch.builder()
                .domainType("POST")
                .domainId(post.getId())
                .targetId(post.getId())
                .targetType("POST")
                .title(titleSample)
                .content(post.getContent())
                .tags(combinedTags)
                .imageUrl(extractPostImage(post))
                .createdAt(post.getCreatedAt())
                .build();
    }

    public void updateFrom(Post post) {
        this.title = generateTitle(post);
        this.content = post.getContent();
        this.tags = generateTags(post);
        this.imageUrl = extractPostImage(post);
    }

    private String generateTitle(Post post) {
        if (post.getContent() == null) return "";
        return post.getContent().length() > 30
                ? post.getContent().substring(0, 30) + "..."
                : post.getContent();
    }

    private String generateTags(Post post) {
        String categoryName = "";
        if (post.getCategory() != null && post.getCategory() != PostCategory.UNDEFINED) {
            categoryName = post.getCategory().getName();
        }

        String tags = (post.getTags() != null) ? post.getTags() : "";
        return (categoryName + " " + tags).trim();
    }

    public static IntegratedSearch from(Route route) {
        return IntegratedSearch.builder()
                .domainType("ROUTE")
                .domainId(route.getId())
                .targetId(route.getId())
                .targetType("ROUTE")
                .title(route.getTitle())
                .content(generateRouteContent(route))
                .tags(generateRouteTags(route))
                .imageUrl(extractRouteImage(route))
                .createdAt(route.getCreatedAt())
                .build();
    }

    private static String generateRouteContent(Route route) {
        StringBuilder sb = new StringBuilder();
        if (route.getIntroduction() != null) {
            sb.append(route.getIntroduction()).append(" ");
        }

        if (route.getRouteItems() != null) {
            for (RouteItem item : route.getRouteItems()) {
                sb.append(item.getPlaceName()).append(" ");
                sb.append(item.getContent()).append(" ");
            }
        }
        return sb.toString().trim();
    }

    private static String generateRouteTags(Route route) {
        StringBuilder sb = new StringBuilder();
        if (route.getRouteTags() != null) {
            for (Route.RouteTag tag : route.getRouteTags()) {
                if (tag.getTheme() != null) {
                    sb.append(tag.getTheme().getDescription()).append(" ");
                }
                if (tag.getTagName() != null) {
                    sb.append(tag.getTagName()).append(" ");
                }
            }
        }
        if (route.getTransportation() != null) {
            String trans =
                    switch (route.getTransportation()) {
                        case WALK -> "도보";
                        case CAR -> "차량";
                        case PUBLIC_TRANSPORTATION -> "대중교통";
                        default -> route.getTransportation().name();
                    };
            sb.append(trans).append(" ");
        }
        return sb.toString().trim();
    }

    public void updateFrom(Route route) {
        this.title = route.getTitle();
        this.content = generateRouteContent(route);
        this.tags = generateRouteTags(route);
        this.imageUrl = extractRouteImage(route);
    }

    private static String extractRouteImage(Route route) {
        String path = null;
        if (route.getCoverImagePath() != null && !route.getCoverImagePath().isEmpty()) {
            path = route.getCoverImagePath();
        } else if (route.getRouteItems() != null && !route.getRouteItems().isEmpty()) {
            RouteItem firstItem = route.getRouteItems().get(0);
            if (firstItem.getRouteItemImages() != null
                    && !firstItem.getRouteItemImages().isEmpty()) {
                path = firstItem.getRouteItemImages().get(0).getImageUrl();
            }
        }
        return formatImageUrl(path); // 가공 메서드 적용
    }

    private static String extractPostImage(Post post) {
        String path =
                (post.getImagePaths() != null && !post.getImagePaths().isEmpty())
                        ? post.getImagePaths().get(0)
                        : null;
        return formatImageUrl(path); // 가공 메서드 적용
    }

    public static IntegratedSearch from(Supporter supporter) {
        return IntegratedSearch.builder()
                .domainType("SUPPORTER")
                .domainId(supporter.getId())
                .targetId(supporter.getId())
                .targetType("SUPPORTER")
                .title(supporter.getName())
                .content(generateSupporterContent(supporter))
                .tags(generateSupporterTags(supporter))
                .imageUrl(formatImageUrl(supporter.getProfileImageUrl()))
                .createdAt(supporter.getCreatedAt())
                .build();
    }

    private static String generateSupporterContent(Supporter supporter) {
        StringBuilder sb = new StringBuilder();
        if (supporter.getShortIntro() != null) {
            String cleanShortIntro = supporter.getShortIntro().replace("|", " ");
            sb.append(cleanShortIntro).append(" ");
        }
        if (supporter.getLocation() != null) sb.append(supporter.getLocation()).append(" ");
        if (supporter.getIntroduction() != null) sb.append(supporter.getIntroduction()).append(" ");
        if (supporter.getExperience() != null) sb.append(supporter.getExperience()).append(" ");
        if (supporter.getUniversity() != null) sb.append(supporter.getUniversity()).append(" ");
        if (supporter.getJobTitle() != null) sb.append(supporter.getJobTitle()).append(" ");

        return sb.toString().trim().replaceAll("\\s+", " ");
    }

    private static String generateSupporterTags(Supporter supporter) {
        StringBuilder sb = new StringBuilder();
        if (supporter.getPartnerType() != null) {
            sb.append(supporter.getPartnerType().name()).append(" ");
        }
        if (supporter.getCategories() != null) {
            supporter.getCategories().forEach(cat -> sb.append(cat.getName()).append(" "));
        }
        return sb.toString().trim();
    }

    public void updateFrom(Supporter supporter) {
        this.title = supporter.getName();
        this.content = generateSupporterContent(supporter);
        this.tags = generateSupporterTags(supporter);
        this.imageUrl = supporter.getProfileImageUrl();
    }

    public static IntegratedSearch from(BenefitPartner partner) {
        return IntegratedSearch.builder()
                .domainType("FRIENDS")
                .domainId(partner.getId())
                .targetId(partner.getId())
                .targetType("FRIENDS")
                .title(partner.getBusinessName())
                .content(generatePartnerContent(partner))
                .tags(generatePartnerTags(partner))
                .imageUrl(formatImageUrl(partner.getPhoto()))
                .createdAt(partner.getCreatedAt())
                .build();
    }

    private static String generatePartnerContent(BenefitPartner partner) {
        StringBuilder sb = new StringBuilder();

        if (partner.getStoreIntroduction() != null)
            sb.append(partner.getStoreIntroduction()).append(" ");
        if (partner.getStoreTagline() != null) sb.append(partner.getStoreTagline()).append(" ");

        if (partner.getMenus() != null) {
            for (PartnerMenu menu : partner.getMenus()) {
                sb.append(menu.getMenuName()).append(" ");
            }
        }
        if (partner.getRoadAddress() != null) sb.append(partner.getRoadAddress()).append(" ");
        if (partner.getBenefit() != null) sb.append(partner.getBenefit()).append(" ");

        return sb.toString().trim().replaceAll("\\s+", " ");
    }

    private static String generatePartnerTags(BenefitPartner partner) {
        StringBuilder sb = new StringBuilder();
        if (partner.getCategory() != null) {
            sb.append(partner.getCategory().name()).append(" ");
        }

        return sb.toString().trim();
    }

    public void updateFrom(BenefitPartner partner) {
        this.title = partner.getBusinessName();
        this.content = generatePartnerContent(partner);
        this.tags = generatePartnerTags(partner);
        this.imageUrl = partner.getPhoto();
    }

    public void setSearchFullText(String fullText) {
        this.searchText = fullText;
    }

    @PrePersist
    @PreUpdate
    public void generateSearchText() {
        this.searchText =
                (title != null ? title : "")
                        + " "
                        + (content != null ? content : "")
                        + " "
                        + (tags != null ? tags : "");
    }

    private static String formatImageUrl(String path) {
        if (path == null || path.isEmpty()) return null;
        if (path.startsWith("http") || path.startsWith("/api/v1/files/images/")) {
            return path;
        }
        return "/api/v1/files/images/" + path;
    }
}
