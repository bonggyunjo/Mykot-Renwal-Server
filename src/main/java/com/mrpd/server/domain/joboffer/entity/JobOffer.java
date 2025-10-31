package com.mrpd.server.domain.joboffer.entity;

import com.mrpd.server.domain.bookmark.entity.BookMark;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 구인 정보를 나타내는 엔티티 클래스
 * 회사 정보, 근무 조건, 지원 방법 등의 구인 정보를 저장합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "job_offer")
@SuperBuilder
public class JobOffer extends BaseEntity {

    /** 회사명 */
    @Column(name = "company_name", nullable = false)
    private String companyName;

    /** 연락처 이메일 */
    @Column(name = "contact_email", nullable = false)
    private String contactEmail;

    /** 근무 지역 */
    @Column(name = "region", nullable = false)
    private String region;

    /** 근무 형태 (정규직, 계약직, 파트타임, 인턴) */
    @Enumerated(EnumType.STRING)
    @Column(name = "work_type", nullable = false)
    private WorkType workType = WorkType.FULLTIME;

    /** 구인 제목 */
    @Column(name = "title", nullable = false)
    private String title;

    /** 비자 조건 */
    @Column(name = "visa_conditions", nullable = false)
    private String visaConditions;

    /** 언어 수준 요구사항 (기본값: ANY) */
    @Column(name = "language_level", nullable = false)
    private String languageLevel = "ANY";

    /** 구인 상세 내용 */
    @Column(name = "content", nullable = false)
    private String content;

    /** 지원 이메일 */
    @Column(name = "apply_email")
    private String applyEmail;

    /** 지원 링크 */
    @Column(name = "apply_link")
    private String applyLink;

    /** 조회수 (기본값: 0) */
    @Column(name = "view_count")
    private Integer viewCount = 0;

    /** 승인 상태 (기본값: PENDING) */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.PENDING;

    /** 이 구인 정보를 북마크한 목록 */
    @OneToMany(mappedBy = "jobOffer", cascade = CascadeType.ALL)
    private List<BookMark> bookMarks;

    /** 구인 정보를 작성한 사용자 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
