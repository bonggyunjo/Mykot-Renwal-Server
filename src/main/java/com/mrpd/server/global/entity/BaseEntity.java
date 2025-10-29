package com.mrpd.server.global.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 모든 엔티티의 기본 클래스
 *
 * <p>모든 엔티티에서 공통으로 사용할 ID, 생성일시, 수정일시를 제공합니다.</p>
 * <p>@MappedSuperclass를 사용하여 상속받은 엔티티들의 필드로 동작합니다.</p>
 */
@Getter
@Setter
@ToString
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BaseEntity {
    /**
     * 엔티티의 고유 식별자
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 생성일시 (자동 관리, 수정 불가)
     */
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 수정일시 (자동 관리)
     */
    @Column(name = "modified_at")
    @LastModifiedDate
    private LocalDateTime modifiedAt;

}
