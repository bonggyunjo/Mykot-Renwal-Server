package com.mrpd.server.domain.friends.dto.response;

import com.mrpd.server.domain.friends.entity.FriendsEditInformation;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.global.annotation.Translate;
import java.time.Instant;
import java.util.List;
import lombok.*;

@Getter
@Builder
public class FriendsEditInformationResponse {
    private Long requestId;
    private Long partnerId;
    private String status;
    @Translate
    private String message;
    @Translate
    private String reason;

    @Translate
    private String businessName;
    @Translate
    private String content;
    private List<String> imageUrls;
    private Instant createdAt;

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
