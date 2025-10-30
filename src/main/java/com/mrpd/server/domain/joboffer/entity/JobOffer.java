package com.mrpd.server.domain.joboffer.entity;

import com.mrpd.server.domain.bookmark.entity.BookMark;
import com.mrpd.server.global.Status;
import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "job_offer")
@SuperBuilder
public class JobOffer extends BaseEntity {

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "contact_email", nullable = false)
    private String contactEmail;

    @Column(name = "region", nullable = false)
    private String region;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_type", nullable = false)
    private WorkType workType = WorkType.FULLTIME;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "visa_conditions", nullable = false)
    private String visaConditions;

    @Column(name = "language_level", nullable = false)
    private String languageLevel = "ANY";

    @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "apply_email")
    private String applyEmail;

    @Column(name = "apply_link")
    private String applyLink;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.PENDING;

    @OneToMany(mappedBy = "jobOffer", cascade = CascadeType.ALL)
    private List<BookMark> bookMarks;

}
