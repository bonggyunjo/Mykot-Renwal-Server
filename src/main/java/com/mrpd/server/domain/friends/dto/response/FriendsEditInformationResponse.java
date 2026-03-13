package com.mrpd.server.domain.friends.dto.response;

import com.mrpd.server.domain.friends.entity.FriendsEditInformation;
import com.mrpd.server.domain.image.service.FileStorageService;
import java.time.LocalDateTime;
import java.util.List;

import com.mrpd.server.global.annotation.Translate;
import lombok.*;

@Getter
@Builder
@Translate
public class FriendsEditInformationResponse {
    private Long requestId;
    private Long partnerId;
    private String status;
    private String message;
    private String reason;

    private String businessName;
    private String content;
    private List<String> imageUrls;
    private LocalDateTime createdAt;

    public static FriendsEditInformationResponse from(
            FriendsEditInformation entity, FileStorageService fileStorageService) {
        return FriendsEditInformationResponse.builder()
                .requestId(entity.getId())
                .partnerId(entity.getBenefitPartner().getId())
                .status(entity.getStatus().name())
                .message(entity.getContent())
                .businessName(entity.getBenefitPartner().getBusinessName())
                .content(entity.getContent())
                .reason(entity.getReason())
                .imageUrls(
                        entity.getImages().stream()
                                .map(
                                        img ->
                                                fileStorageService.getFriendsImageUrl(
                                                        img.getImagePath()))
                                .toList())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
