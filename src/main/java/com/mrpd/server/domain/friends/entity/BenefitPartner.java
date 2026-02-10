package com.mrpd.server.domain.friends.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@Table(name = "friends")
@NoArgsConstructor
@SuperBuilder
public class BenefitPartner extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "business_name", nullable = false)
    private String businessName;

    @Column(name = "business_number", nullable = false)
    private String businessNumber;

    @OneToMany(mappedBy = "benefitPartner", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<FriendsLicenseImage> licenseImages = new ArrayList<>();

    public void addLicenseImage(FriendsLicenseImage image) {
        this.licenseImages.add(image);
        image.setBenefitPartner(this);
    }

    @Column(name = "store_introduction", columnDefinition = "TEXT")
    private String storeIntroduction;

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

    @Column(name = "zip_code", nullable = false)
    private String zipCode;

    @Column(name = "road_address", nullable = false)
    private String roadAddress;

    @Column(name = "detail_address")
    private String detailAddress;

    private String subwayInfo;
    private String busInfo;
    private String parkingInfo;

    @Column(name = "benefit")
    private String benefit;

    @Column(name = "photo", nullable = false)
    private String photo;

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

    @Column(name = "min_price")
    private Long minPrice;

    public void updateMinPrice() {
        if (this.menus == null || this.menus.isEmpty()) {
            this.minPrice = 0L;
            return;
        }

        this.minPrice =
                this.menus.stream().map(PartnerMenu::getPrice).min(Long::compare).orElse(0L);
    }

    @PrePersist
    @PreUpdate
    public void preSave() {
        this.updateMinPrice();
    }

    public void addImage(FriendsImage image) {
        this.images.add(image);
        if (image.getBenefitPartner() != this) {
            image.setBenefitPartner(this);
        }
    }

    @OneToMany(mappedBy = "benefitPartner", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<GoogleReviews> googleReviews = new ArrayList<>();

    public void addGoogleReview(GoogleReviews review) {
        this.googleReviews.add(review);
        review.setBenefitPartner(this);
    }

    @Column(name = "google_rating")
    private String googleRating;

    @Column(name = "google_review_count")
    private String googleReviewCount;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    @Builder.Default
    @Column(nullable = false)
    private boolean isOfficial = false;

    @Column(unique = true)
    private String externalId;

    @Enumerated(EnumType.STRING)
    private DataSource source;

    public enum DataSource {
        TOUR_API,
        USER_REG
    }
}
