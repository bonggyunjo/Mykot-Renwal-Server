package com.mrpd.server.domain.popup.entity;

import com.mrpd.server.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Popup extends BaseEntity {
    private String title;
    private String imageUrl;
    private String linkUrl;

    @Column(name = "is_active")
    private boolean isActive;
    
    private int displayOrder;

    public void updateStatus(boolean isActive){
        this.isActive = isActive;
    }
    
}
