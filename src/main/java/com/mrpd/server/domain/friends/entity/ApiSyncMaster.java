package com.mrpd.server.domain.friends.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.AllArgsConstructor; // 추가

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiSyncMaster {
    @Id
    private String category;
    private int lastSuccessPage;
    private String lastModifiedTime;
    private LocalDateTime lastSyncUpdatedAt;

    public ApiSyncMaster(String category, int lastSuccessPage, String lastModifiedTime) {
        this.category = category;
        this.lastSuccessPage = lastSuccessPage;
        this.lastModifiedTime = lastModifiedTime;
        this.lastSyncUpdatedAt = LocalDateTime.now();
    }

    public void updatePage(int pageNo) {
        this.lastSuccessPage = pageNo;
        this.lastSyncUpdatedAt = LocalDateTime.now();
    }

    public void resetPage() {
        this.lastSuccessPage = 0;
        this.lastSyncUpdatedAt = LocalDateTime.now();
    }

    public void updateModifiedTime(String modifiedTime) {
        this.lastModifiedTime = modifiedTime;
        this.lastSyncUpdatedAt = LocalDateTime.now();
    }
}