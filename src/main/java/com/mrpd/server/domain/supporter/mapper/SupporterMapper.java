package com.mrpd.server.domain.supporter.mapper;

import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.Category;
import com.mrpd.server.domain.supporter.entity.Supporter;
import com.mrpd.server.domain.supporter.entity.SupporterAttachment;
import com.mrpd.server.domain.supporter.entity.SupporterLanguage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SupporterMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "adminComment", ignore = true)
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "languages", ignore = true)
    @Mapping(target = "profileImageUrl", ignore = true)
    Supporter toEntity(SupporterRequest request);

    @Mapping(target = "partnerType", expression = "java(supporter.getPartnerType().name())")
    @Mapping(target = "email", source = "user.email")
    SupporterResponse toResponse(Supporter supporter);

    SupporterResponse.CategoryDto toCategoryDto(Category category);

    SupporterRequest.LanguageDto toLanguageDto(SupporterLanguage language);

    @Mapping(target = "fileUrl", source = "fileUrl")
    @Mapping(target = "fileName", source = "fileName")
    @Mapping(target = "fileType", source = "fileType")
    SupporterResponse.AttachmentDto toAttachmentDto(SupporterAttachment attachment);
}
