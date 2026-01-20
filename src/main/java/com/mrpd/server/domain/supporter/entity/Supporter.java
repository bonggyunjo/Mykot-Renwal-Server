package com.mrpd.server.domain.supporter.entity;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "supporters")
public class Supporter extends BaseEntity {

    /**
     * 1. 로그인 유저 정보 (필수 연동)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * 2. 기본 인적사항 (HTML Step 1)
     */
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false)
    private String gender;

    @Column(nullable = false)
    private String university;

    @Column(nullable = false)
    private String major;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String email;

    /**
     * 3. 언어 및 체류 정보 (HTML Step 2)
     */
    @Column(nullable = false)
    private String nationality;

    @Column(nullable = false)
    private String visaType;

    @Column(nullable = false)
    private String communicationAbility;

    private String topikScore;

    /**
     * 4. 역량 및 SNS 채널 (HTML Step 3 - 중복 선택 처리)
     */
    @ElementCollection
    @CollectionTable(name = "supporter_offline_skills", joinColumns = @JoinColumn(name = "supporter_id"))
    @Column(name = "skill")
    private List<String> offlineSkills = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "supporter_online_skills", joinColumns = @JoinColumn(name = "supporter_id"))
    @Column(name = "skill")
    private List<String> onlineSkills = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "supporter_sns_channels", joinColumns = @JoinColumn(name = "supporter_id"))
    @Column(name = "channel")
    private List<String> snsChannels = new ArrayList<>();

    private String followerCount;
    private String partTimeExperience;
    private String snsUrl;

    /**
     * 5. 지원 동기 및 전략 (HTML Step 4)
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String motivation;

    /**
     * 6. 관리자 심사 관련 (요청사항 반영)
     */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.PENDING;

    private String adminComment;

    @Builder.Default
    private boolean officialSupporter = false;
    @ManyToMany
    @JoinTable(
            name = "supporter_category_map",
            joinColumns = @JoinColumn(name = "supporter_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> categories = new ArrayList<>();
}