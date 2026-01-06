package com.mrpd.server.domain.supporter.dto;

import com.mrpd.server.global.Status;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter
public class SupporterResponse {
    private Long id;
    private String name;
    private String gender;
    private String university;
    private String major;
    private String email;
    private String phoneNumber;
    private String nationality;
    private String visaType;
    private List<String> offlineSkills;
    private List<String> onlineSkills;
    private List<String> snsChannels;
    private String snsUrl;
    private String followerCount;
    private String motivation;
    private Status status;
    private String adminComment;
    private LocalDateTime createdAt;
    private boolean isOfficialSupporter;

    private List<CategoryDto> categories;

    @Getter @Setter
    public static class CategoryDto {
        private Long id;
        private String name;
        private String icon;
        private String code;
    }
}