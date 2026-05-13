package com.mrpd.server.domain.supporter.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "supporters")
public class Supporter extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /** 유형 구분 (STUDENT, EXPERT) */
    @Enumerated(EnumType.STRING)
    private PartnerType partnerType;

    /** 공통 정보 */
    private String name;

    private String phoneNumber;

    private String profileImageUrl;

    @Column(columnDefinition = "TEXT")
    private String experience;

    @Column(length = 500)
    private String shortIntro;

    @Enumerated(EnumType.STRING)
    private GuidingDuration guidingDuration;

    /** 대학생 서포터즈 전용 */
    private String university;

    /** 전문가 파트너 전용 */
    private String jobTitle;

    private Long serviceRate;
    private String rateType;

    private String bankName;
    private String accountNumber;
    private String accountHolder;

    /** 상세 프로필 */
    @Column(columnDefinition = "TEXT")
    private String introduction;

    /** 관리자 심사 */
    private String adminComment;

    /** 상태 관리 */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.PENDING;

    /** 1:N 관계 - 사용 가능 언어 (언어 + 레벨) */
    @ElementCollection
    @CollectionTable(name = "supporter_languages", joinColumns = @JoinColumn(name = "supporter_id"))
    @Builder.Default
    private Set<SupporterLanguage> languages = new LinkedHashSet<>();

    /** 1:N 관계 - 첨부 파일 (재학증명서, 자격증 PDF 등 다중 첨부) */
    @OneToMany(mappedBy = "supporter", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<SupporterAttachment> attachments = new LinkedHashSet<>();

    /** M:N 관계 - 활동 분야 */
    @ManyToMany
    @JoinTable(
            name = "supporter_category_map",
            joinColumns = @JoinColumn(name = "supporter_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"))
    @Builder.Default
    private Set<Category> categories = new LinkedHashSet<>();

    @Builder.Default private boolean drivingAvailable = false;

    @OneToMany(mappedBy = "supporter", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<SupporterSchedule> schedules = new LinkedHashSet<>();

    @Column(name = "sns")
    private String sns;

    @Column(name = "location")
    private String location;

    @ElementCollection
    @CollectionTable(
            name = "supporter_certifications",
            joinColumns = @JoinColumn(name = "supporter_id"))
    @Builder.Default
    private Set<SupporterCertification> certifications = new LinkedHashSet<>();

    @Builder.Default private boolean foreignServiceAvailable = false;

    @Column(name = "custom_fee_rate", nullable = false)
    private Double customFeeRate = 0.15;

    @OneToMany(mappedBy = "supporter", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SupporterOption> additionalOptions = new ArrayList<>();

    public void addOption(SupporterOption option) {
        additionalOptions.add(option);
        option.setSupporter(this);
    }
}
