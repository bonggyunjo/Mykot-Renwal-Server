package com.mrpd.server.domain.friends.entity;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiSyncMaster {
    @Id private String category;
    private int lastSuccessPage;
    private String lastModifiedTime;
    private Instant lastSyncUpdatedAt;

    public ApiSyncMaster(String category, int lastSuccessPage, String lastModifiedTime) {
        this.category = category;
        this.lastSuccessPage = lastSuccessPage;
        this.lastModifiedTime = lastModifiedTime;
        this.lastSyncUpdatedAt = Instant.now();
    }

    public void updatePage(int pageNo) {
        this.lastSuccessPage = pageNo;
        this.lastSyncUpdatedAt = Instant.now();
    }

    public void resetPage() {
        this.lastSuccessPage = 0;
        this.lastSyncUpdatedAt = Instant.now();
    }

    public void updateModifiedTime(String modifiedTime) {
        this.lastModifiedTime = modifiedTime;
        this.lastSyncUpdatedAt = Instant.now();
    }
}
