package com.mrpd.server.domain.user.entity;

import com.mrpd.server.domain.bookmark.entity.BookMark;
import com.mrpd.server.domain.expert.entity.Expert;
import com.mrpd.server.domain.friends.entity.BenefitPartner;
import com.mrpd.server.domain.joboffer.entity.JobOffer;
import com.mrpd.server.domain.loginhistory.entity.LoginHistory;
import com.mrpd.server.domain.passwordchage.entity.PasswordReset;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.postcomment.entity.PostComment;
import com.mrpd.server.domain.postlike.entity.PostLike;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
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

    /** 웹용 토큰 */
    @Column(columnDefinition = "TEXT")
    private String webRefreshToken;

    /** 앱용 토큰 */
    @Column(columnDefinition = "TEXT")
    private String appRefreshToken;

    public String getRefreshTokenByPlatform(String platform) {
        return "app".equals(platform) ? appRefreshToken : webRefreshToken;
    }

    public void setRefreshTokenByPlatform(String platform, String token) {
        if ("app".equals(platform)) {
            this.appRefreshToken = token;
        } else {
            this.webRefreshToken = token;
        }
    }

    /** 소셜 로그인 제공자 (예: "GOOGLE", "KAKAO") */
    @Column(name = "sso_provider", length = 50)
    private String ssoProvider;

    /** 유저 역활 (예: "ADMIN", "USER") */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role_name")
    @Builder.Default
    private Set<Role> roles = new HashSet<>(Set.of(Role.USER));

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
        return roles.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.name()))
                .collect(java.util.stream.Collectors.toSet());
    }

    // 회원 탈퇴 처리 메서드
    public void withdraw() {
        String now = java.time.LocalDateTime.now().toString();

        this.deletedAt = java.time.LocalDateTime.now();

        this.accountId = "del_" + this.getId() + "_" + now + "_" + this.accountId;
        this.email = "del_" + this.getId() + "_" + now + "_" + this.email;
        this.nickname = "del_" + this.nickname + "#" + this.getId();

        this.phone = "";
    }

    public enum WithdrawalReasonType {
        INFREQUENT_USE("이용 빈도가 낮음"),
        LACK_OF_CONTENT("원하는 콘텐츠나 정보가 부족함"),
        INCONVENIENT_UI("UI/UX 및 기능 이용이 불편함"),
        COMPETITOR_SERVICE("타 서비스를 이용하기 위함"),
        PRIVACY_CONCERNS("개인정보 노출 및 보안이 우려됨"),
        OTHER("기타 (직접 입력)");

        private final String description;

        WithdrawalReasonType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    @OneToOne(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private Supporter supporter;

    public boolean isAdmin() {
        return this.roles != null && this.roles.contains(Role.ADMIN);
    }
}
