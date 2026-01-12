package com.mrpd.server.domain.friends.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name="friends")
@NoArgsConstructor
@SuperBuilder
public class BenefitPartner extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "business_name", nullable = false)
    private String businessName;

    @Column(name = "store_tagline")
    private String storeTagline;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private PartnerCategory category;

    @Column(name = "contactNumber", nullable = false)
    private String contactNumber;

    @Column(name = "businessHours", nullable = false)
    private String businessHours;
    private String offDays;
    private String breakTime;

    @Column(name = "city", nullable = false)
    private String city;
    @Column(name = "district", nullable = false)
    private String district;
    @Column(name = "roadAddress", nullable = false)
    private String roadAddress;
    private String detailAddress;

    private String subwayInfo;
    private String busInfo;
    private String parkingInfo;

    @Column(name = "benefit")
    private String benefit;

    // 매장 대표이미지
    @Column(name = "photo", nullable = false)
    private String photo;

    // 추가할 상세이미지
    @OneToMany(mappedBy = "benefitPartner", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<FriendsImage> images = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.PENDING;

    @OneToMany(mappedBy = "benefitPartner", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PartnerMenu> menus = new ArrayList<>();

    public void addImage(FriendsImage image) {
        this.images.add(image);
        if (image.getBenefitPartner() != this) {
            image.setBenefitPartner(this);
        }
    }

    @OneToMany(mappedBy = "benefitPartner", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<GoogleReviews> googleReviews = new ArrayList<>();

    // 편의 메서드
    public void addGoogleReview(GoogleReviews review) {
        this.googleReviews.add(review);
        review.setBenefitPartner(this);
    }

    @Column(name = "google_rating")
    private String googleRating;

    @Column(name = "google_review_count")
    private String googleReviewCount;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason; // 반려 사유 저장 컬럼

}
