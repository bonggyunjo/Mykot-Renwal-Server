package com.mrpd.server.domain.supporter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter @Setter
public class SupporterRequest {
    /**
     기본 인적 사항
     */
    @NotBlank private String name;
    @NotBlank private String birthDate;
    @NotBlank private String gender;
    @NotBlank private String university;
    @NotBlank private String major;
    @NotBlank private String address;
    @NotBlank private String phoneNumber;
    @NotBlank private String email;

    /**
     언어 및 체류
     */
    @NotBlank private String nationality;
    @NotBlank private String visaType;
    @NotBlank private String communicationAbility;
    private String topikScore;

    /**
     역량 (중복 선택 가능하므로 List)
     */
    private List<String> offlineSkills;
    private List<String> onlineSkills;
    private List<String> snsChannels;
    private String followerCount;
    private String partTimeExperience;
    private String snsUrl;
    /**
    지원 동기
     */
    @NotBlank private String motivation;

    /**
     지원자가 서포터즈 신청을 체크했는지 여부
     */
    private Boolean isApplyingForSupporter;

    private List<Long> categoryIds;
}