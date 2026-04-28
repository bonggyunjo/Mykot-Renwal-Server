package com.mrpd.server.domain.search.entity;

import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.entity.PostCategory;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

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

    public static IntegratedSearch from(Post post) {
        String titleSample = post.getContent() != null && post.getContent().length() > 30
                ? post.getContent().substring(0, 30) + "..."
                : post.getContent();

        String combinedTags = (post.getCategory() != null ? post.getCategory().getName() : "")
                + " " + (post.getTags() != null ? post.getTags() : "");

        return IntegratedSearch.builder()
                .domainType("POST")
                .domainId(post.getId())
                .title(titleSample)
                .content(post.getContent())
                .tags(combinedTags)
                .createdAt(post.getCreatedAt())
                .build();
    }
    public void updateFrom(Post post) {
        this.title = generateTitle(post);
        this.content = post.getContent();
        this.tags = generateTags(post);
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
}


