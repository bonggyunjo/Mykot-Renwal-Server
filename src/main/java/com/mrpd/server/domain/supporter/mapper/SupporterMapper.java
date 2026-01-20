package com.mrpd.server.domain.supporter.mapper;

import com.mrpd.server.domain.supporter.dto.SupporterRequest;
import com.mrpd.server.domain.supporter.dto.SupporterResponse;
import com.mrpd.server.domain.supporter.entity.Category;
import com.mrpd.server.domain.supporter.entity.Supporter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SupporterMapper {

    @Mapping(
            target = "birthDate",
            expression = "java(java.time.LocalDate.parse(request.getBirthDate()))")
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "officialSupporter", ignore = true)
    Supporter toEntity(SupporterRequest request);

    SupporterResponse toResponse(Supporter supporter);

    SupporterResponse.CategoryDto toCategoryDto(Category category);
}
