package com.mrpd.server.domain.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mrpd.server.domain.bookmark.entity.BookMark;
import com.mrpd.server.domain.expert.entity.Expert;
import com.mrpd.server.domain.friends.entity.BenefitPartner;
import com.mrpd.server.domain.joboffer.entity.JobOffer;
import com.mrpd.server.domain.loginhistory.entity.LoginHistory;
import com.mrpd.server.domain.passwordchage.entity.PasswordReset;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.postcomment.entity.PostComment;
import com.mrpd.server.domain.postlike.entity.PostLike;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * 사용자 엔티티
 *
 * <p>시스템의 사용자 정보를 담는 엔티티입니다.
 *
 * <p>일반 로그인과 SSO 로그인을 모두 지원합니다.
 */
@Entity
@Getter
@Setter
@Table(name = "users")
@NoArgsConstructor
@SuperBuilder
public class User extends BaseEntity {

    /** 로그인 아이디 */
    @Column(name = "account_id", nullable = false, unique = true)
    private String accountId;

    /** 프로필 이미지 경로 */
    @Column(name = "profile", length = 512)
    private String profile;

    /** 비밀번호 (암호화되어 저장됨) */
    @Column(name = "password")
    private String password;

    /** 닉네임 */
    @Column(name = "nickname", unique = true)
    private String nickname;

    /** 이름 */
    @Column(name = "name", length = 50)
    private String name;

    /** 이메일 주소 */
    @Column(name = "email", unique = true)
    private String email;

    /** 전화번호 */
    @Column(name = "phone")
    private String phone;

    /** 언어 설정 */
    @Column(name = "language", length = 10)
    @Builder.Default
    private String language = "ko";

    /** 탈퇴 일시 (Soft Delete 용) */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /** Refresh Token (응답에서 제외됨) */
    @JsonIgnore
    @Column(name = "refresh_token", length = 512)
    private String refreshToken;

    /** 소셜 로그인 제공자 (예: "GOOGLE", "KAKAO") */
    @Column(name = "sso_provider", length = 50)
    private String ssoProvider;

    /** 유저 역활 (예: "ADMIN", "USER") */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 50, nullable = false)
    @Builder.Default
    private Role role = Role.USER;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<BenefitPartner> benefitPartner;

    @OneToOne(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private Expert expert;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<PostLike> postLike;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<Post> post;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<BookMark> bookMark;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<PostComment> postComment;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<JobOffer> jobOffer;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<LoginHistory> loginHistory;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<PasswordReset> passwordReset;

    public Set<GrantedAuthority> getAuthorities() {
        return Set.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    // 회원 탈퇴 처리 메서드
    public void withdraw() {
        String now = java.time.LocalDateTime.now().toString();

        // 1. Soft Delete (삭제 시간 기록)
        this.deletedAt = java.time.LocalDateTime.now();

        // 2. 고유 정보 마스킹 (Unique 제약 회피 & 재가입 허용)
        // 형식: del_{pk}_{timestamp}_{original}
        this.accountId = "del_" + this.getId() + "_" + now + "_" + this.accountId;
        this.email = "del_" + this.getId() + "_" + now + "_" + this.email;
        this.nickname = "알수없음_" + this.getId(); // 닉네임은 단순하게 변경

        // 3. 개인정보 파기
        this.phone = ""; // 전화번호 삭제
    }
}
