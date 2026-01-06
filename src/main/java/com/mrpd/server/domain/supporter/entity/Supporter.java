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
    private String name;        // 이름

    @Column(nullable = false)
    private LocalDate birthDate; // 생년월일

    @Column(nullable = false)
    private String gender;      // 성별 (male, female)

    @Column(nullable = false)
    private String university;  // 소속 대학교

    @Column(nullable = false)
    private String major;       // 전공

    @Column(nullable = false)
    private String address;     // 현재 거주지

    @Column(nullable = false)
    private String phoneNumber; // 연락처

    @Column(nullable = false)
    private String email;       // 이메일

    /**
     * 3. 언어 및 체류 정보 (HTML Step 2)
     */
    @Column(nullable = false)
    private String nationality;        // 국적

    @Column(nullable = false)
    private String visaType;           // 체류 비자

    @Column(nullable = false)
    private String communicationAbility; // 실무 소통 능력

    private String topikScore;         // TOPIK 성적

    /**
     * 4. 역량 및 SNS 채널 (HTML Step 3 - 중복 선택 처리)
     */
    @ElementCollection
    @CollectionTable(name = "supporter_offline_skills", joinColumns = @JoinColumn(name = "supporter_id"))
    @Column(name = "skill")
    private List<String> offlineSkills = new ArrayList<>(); // 오프라인 섭외 역량

    @ElementCollection
    @CollectionTable(name = "supporter_online_skills", joinColumns = @JoinColumn(name = "supporter_id"))
    @Column(name = "skill")
    private List<String> onlineSkills = new ArrayList<>();  // 온라인 콘텐츠 역량

    @ElementCollection
    @CollectionTable(name = "supporter_sns_channels", joinColumns = @JoinColumn(name = "supporter_id"))
    @Column(name = "channel")
    private List<String> snsChannels = new ArrayList<>();    // 활동 SNS 채널

    private String followerCount;       // 총 팔로워 수
    private String partTimeExperience;  // 한국 알바 경력
    private String snsUrl;              // 운영 중인 SNS URL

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