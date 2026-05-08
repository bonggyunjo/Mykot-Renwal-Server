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
        return IntegratedSearch.builder()
                .domainType("POST")
                .domainId(post.getId())
                .targetId(post.getId())
                .targetType("POST")
                .title(generatePostTitle(post))
                .content(post.getContent())
                .tags(generatePostTags(post))
                .imageUrl(formatImageUrl(extractPostImage(post)))
                .createdAt(post.getCreatedAt())
                .build();
    }

    public void updateFrom(Post post) {
        this.title = generatePostTitle(post);
        this.content = post.getContent();
        this.tags = generatePostTags(post);
        this.imageUrl = formatImageUrl(extractPostImage(post));
    }

    private static String generatePostTitle(Post post) {
        if (post.getContent() == null) return "";
        return post.getContent().length() > 30
                ? post.getContent().substring(0, 30) + "..."
                : post.getContent();
    }

    private static String generatePostTags(Post post) {
        String categoryName =
                (post.getCategory() != null && post.getCategory() != PostCategory.UNDEFINED)
                        ? post.getCategory().getName()
                        : "";
        String tags = (post.getTags() != null) ? post.getTags() : "";
        return (categoryName + " " + tags).trim();
    }

    private static String extractPostImage(Post post) {
        return (post.getImagePaths() != null && !post.getImagePaths().isEmpty())
                ? post.getImagePaths().get(0)
                : null;
    }

    // --- Route (로컬 루트) 매핑 ---
    public static IntegratedSearch from(Route route) {
        return IntegratedSearch.builder()
                .domainType("ROUTE")
                .domainId(route.getId())
                .targetId(route.getId())
                .targetType("ROUTE")
                .title(route.getTitle())
                .content(generateRouteContent(route))
                .tags(generateRouteTags(route))
                .imageUrl(formatImageUrl(route.getCoverImagePath()))
                .createdAt(route.getCreatedAt())
                .build();
    }

    public void updateFrom(Route route) {
        this.title = route.getTitle();
        this.content = generateRouteContent(route);
        this.tags = generateRouteTags(route);
        this.imageUrl = formatImageUrl(route.getCoverImagePath());
    }

    private static String generateRouteContent(Route route) {
        StringBuilder sb = new StringBuilder();
        if (route.getIntroduction() != null) sb.append(route.getIntroduction()).append(" ");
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
                if (tag.getTheme() != null) sb.append(tag.getTheme().getDescription()).append(" ");
                if (tag.getTagName() != null) sb.append(tag.getTagName()).append(" ");
            }
        }
        return sb.toString().trim();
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
                .imageUrl(formatUserImageUrl(supporter.getProfileImageUrl()))
                .createdAt(supporter.getCreatedAt())
                .build();
    }

    public void updateFrom(Supporter supporter) {
        this.title = supporter.getName();
        this.content = generateSupporterContent(supporter);
        this.tags = generateSupporterTags(supporter);
        this.imageUrl = formatUserImageUrl(supporter.getProfileImageUrl());
    }

    private static String generateSupporterContent(Supporter supporter) {
        StringBuilder sb = new StringBuilder();
        if (supporter.getShortIntro() != null)
            sb.append(supporter.getShortIntro().replace("|", " ")).append(" ");
        if (supporter.getLocation() != null) sb.append(supporter.getLocation()).append(" ");
        if (supporter.getIntroduction() != null) sb.append(supporter.getIntroduction()).append(" ");
        return sb.toString().trim().replaceAll("\\s+", " ");
    }

    private static String generateSupporterTags(Supporter supporter) {
        StringBuilder sb = new StringBuilder();
        if (supporter.getPartnerType() != null)
            sb.append(supporter.getPartnerType().name()).append(" ");
        if (supporter.getCategories() != null) {
            supporter.getCategories().forEach(cat -> sb.append(cat.getName()).append(" "));
        }
        return sb.toString().trim();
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

    public void updateFrom(BenefitPartner partner) {
        this.title = partner.getBusinessName();
        this.content = generatePartnerContent(partner);
        this.tags = generatePartnerTags(partner);
        this.imageUrl = formatImageUrl(partner.getPhoto());
    }

    private static String generatePartnerContent(BenefitPartner partner) {
        StringBuilder sb = new StringBuilder();
        if (partner.getStoreIntroduction() != null)
            sb.append(partner.getStoreIntroduction()).append(" ");
        if (partner.getMenus() != null) {
            for (PartnerMenu menu : partner.getMenus()) sb.append(menu.getMenuName()).append(" ");
        }
        return sb.toString().trim().replaceAll("\\s+", " ");
    }

    private static String generatePartnerTags(BenefitPartner partner) {
        return partner.getCategory() != null ? partner.getCategory().name() : "";
    }

    private static String formatImageUrl(String path) {
        if (path == null || path.isEmpty()) return null;
        if (path.startsWith("http") || path.startsWith("/api/v1/files/images/")) {
            return path;
        }/
        return "/api/v1/files/images/" + path;
    }

    private static String formatUserImageUrl(String path) {
        if (path == null || path.isEmpty()) return null;
        if (path.startsWith("http") || path.startsWith("/api/v1/files/users/profile/")) {
            return path;
        }
        return "/api/v1/files/users/" + path;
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
}
