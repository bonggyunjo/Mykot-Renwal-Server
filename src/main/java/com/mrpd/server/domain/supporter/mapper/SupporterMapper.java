package com.mrpd.server.domain.supporter.mapper;

import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.Category;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.entity.SupporterAttachment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SupporterMapper {

    /**
     * Request DTO -> Entity 변환
     * 서비스 로직에서 직접 처리하는 필드들은 ignore 처리합니다.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "adminComment", ignore = true)
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "languages", ignore = true)
    @Mapping(target = "profileImageUrl", ignore = true)
    Supporter toEntity(SupporterRequest request);

    /**
     * Entity -> Response DTO 변환
     */
    @Mapping(target = "partnerType", expression = "java(supporter.getPartnerType().name())")
    SupporterResponse toResponse(Supporter supporter);

    /**
     * 카테고리 매핑
     */
    SupporterResponse.CategoryDto toCategoryDto(Category category);

    /**
     * 첨부파일 매핑
     */
    @Mapping(target = "fileUrl", source = "fileUrl")
    @Mapping(target = "fileName", source = "fileName")
    @Mapping(target = "fileType", source = "fileType")
    SupporterResponse.AttachmentDto toAttachmentDto(SupporterAttachment attachment);
}