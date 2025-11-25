package com.mrpd.server.domain.expert.mapper;

import com.mrpd.server.domain.expert.dto.request.CreateExpertRequest;
import com.mrpd.server.domain.expert.dto.response.CreateExpertResponse;
import com.mrpd.server.domain.expert.dto.response.ExpertDetailResponse;
import com.mrpd.server.domain.expert.entity.Expert;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-25T11:16:33+0900",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Oracle Corporation)"
)
@Component
public class ExpertMapperImpl implements ExpertMapper {

    @Override
    public CreateExpertResponse toCreateExpertDto(Expert expert) {
        if ( expert == null ) {
            return null;
        }

        CreateExpertResponse.CreateExpertResponseBuilder createExpertResponse = CreateExpertResponse.builder();

        createExpertResponse.id( expert.getId() );
        createExpertResponse.name( expert.getName() );
        createExpertResponse.email( expert.getEmail() );
        createExpertResponse.phone( expert.getPhone() );
        createExpertResponse.city( expert.getCity() );
        createExpertResponse.specialty( expert.getSpecialty() );
        createExpertResponse.status( expert.getStatus() );
        createExpertResponse.visibility( expert.getVisibility() );
        createExpertResponse.createdAt( expert.getCreatedAt() );

        return createExpertResponse.build();
    }

    @Override
    public ExpertDetailResponse toDetailDto(Expert expert) {
        if ( expert == null ) {
            return null;
        }

        ExpertDetailResponse.ExpertDetailResponseBuilder expertDetailResponse = ExpertDetailResponse.builder();

        expertDetailResponse.id( expert.getId() );
        expertDetailResponse.name( expert.getName() );
        expertDetailResponse.email( expert.getEmail() );
        expertDetailResponse.phone( expert.getPhone() );
        expertDetailResponse.website( expert.getWebsite() );
        expertDetailResponse.city( expert.getCity() );
        expertDetailResponse.bio( expert.getBio() );
        expertDetailResponse.hours( expert.getHours() );
        expertDetailResponse.timezone( expert.getTimezone() );
        expertDetailResponse.region( expert.getRegion() );
        expertDetailResponse.meet( expert.getMeet() );
        expertDetailResponse.policy( expert.getPolicy() );
        expertDetailResponse.status( expert.getStatus() );
        expertDetailResponse.visibility( expert.getVisibility() );
        expertDetailResponse.specialty( expert.getSpecialty() );
        expertDetailResponse.createdAt( expert.getCreatedAt() );
        expertDetailResponse.modifiedAt( expert.getModifiedAt() );

        return expertDetailResponse.build();
    }

    @Override
    public Expert toEntity(CreateExpertRequest request) {
        if ( request == null ) {
            return null;
        }

        Expert.ExpertBuilder<?, ?> expert = Expert.builder();

        expert.name( request.getName() );
        expert.email( request.getEmail() );
        expert.phone( request.getPhone() );
        expert.website( request.getWebsite() );
        expert.city( request.getCity() );
        expert.bio( request.getBio() );
        expert.hours( request.getHours() );
        expert.timezone( request.getTimezone() );
        expert.region( request.getRegion() );
        expert.meet( request.getMeet() );
        expert.policy( request.getPolicy() );
        expert.visibility( request.getVisibility() );
        expert.specialty( request.getSpecialty() );

        return expert.build();
    }
}
