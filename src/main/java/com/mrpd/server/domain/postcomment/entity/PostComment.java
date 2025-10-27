package com.mrpd.server.domain.postcomment.entity;

import com.mrpd.server.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table(name="post_comment")
public class PostComment extends BaseEntity {

    @Column(name = "comment", nullable = false)
    private String comment;

}
