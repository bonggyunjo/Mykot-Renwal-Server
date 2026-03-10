package com.mrpd.server.domain.supporter.mapper;

import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.*;
import java.util.Arrays;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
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
    @Mapping(target = "guidingDuration", source = "guidingDuration")
    @Mapping(target = "weekdayStartTime", source = "weekdayStartTime", dateFormat = "HH:mm")
    @Mapping(target = "weekdayEndTime", source = "weekdayEndTime", dateFormat = "HH:mm")
    @Mapping(target = "weekendStartTime", source = "weekendStartTime", dateFormat = "HH:mm")
    @Mapping(target = "weekendEndTime", source = "weekendEndTime", dateFormat = "HH:mm")
    @Mapping(target = "weekdayDays", expression = "java(mapListToString(request.getWeekdayDays()))")
    @Mapping(target = "weekendDays", expression = "java(mapListToString(request.getWeekendDays()))")
    Supporter toEntity(SupporterRequest request);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "adminComment", ignore = true)
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "languages", ignore = true)
    @Mapping(target = "profileImageUrl", ignore = true)
    @Mapping(target = "guidingDuration", source = "guidingDuration")
    @Mapping(target = "weekdayStartTime", source = "weekdayStartTime", dateFormat = "HH:mm")
    @Mapping(target = "weekdayEndTime", source = "weekdayEndTime", dateFormat = "HH:mm")
    @Mapping(target = "weekendStartTime", source = "weekendStartTime", dateFormat = "HH:mm")
    @Mapping(target = "weekendEndTime", source = "weekendEndTime", dateFormat = "HH:mm")
    @Mapping(target = "weekdayDays", expression = "java(mapListToString(request.getWeekdayDays()))")
    @Mapping(target = "weekendDays", expression = "java(mapListToString(request.getWeekendDays()))")
    void updateFromRequest(SupporterRequest request, @MappingTarget Supporter supporter);

    @Mapping(target = "partnerType", expression = "java(supporter.getPartnerType().name())")
    @Mapping(target = "email", source = "user.email")
    @Mapping(
            target = "guidingDuration",
            expression =
                    "java(supporter.getGuidingDuration() != null ? supporter.getGuidingDuration().getDescription() : null)")
    @Mapping(
            target = "weekdayDays",
            expression = "java(mapStringToList(supporter.getWeekdayDays()))")
    @Mapping(
            target = "weekendDays",
            expression = "java(mapStringToList(supporter.getWeekendDays()))")
    SupporterResponse toResponse(Supporter supporter);

    default String mapListToString(List<String> list) {
        return (list == null || list.isEmpty()) ? null : String.join(",", list);
    }

    default List<String> mapStringToList(String str) {
        return (str == null || str.isEmpty()) ? null : Arrays.asList(str.split(","));
    }

    SupporterResponse.CategoryDto toCategoryDto(Category category);

    SupporterRequest.LanguageDto toLanguageDto(SupporterLanguage language);

    SupporterResponse.AttachmentDto toAttachmentDto(SupporterAttachment attachment);
}
