package com.mrpd.server.domain.benefitpartner.mapper;

import com.mrpd.server.domain.benefitpartner.dto.request.CreateBenefitPartnerRequest;
import com.mrpd.server.domain.benefitpartner.dto.request.UpdateBenefitPartnerRequest;
import com.mrpd.server.domain.benefitpartner.dto.response.BenefitPartnerDetailResponse;
import com.mrpd.server.domain.benefitpartner.dto.response.CreateBenefitPartnerResponse;
import com.mrpd.server.domain.benefitpartner.entity.BenefitPartner;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-25T11:34:52+0900",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Oracle Corporation)"
)
@Component
public class BenefitPartnerMapperImpl implements BenefitPartnerMapper {

    @Override
    public CreateBenefitPartnerResponse toCreateBenefitPartnerDto(BenefitPartner benefitPartner) {
        if ( benefitPartner == null ) {
            return null;
        }

        CreateBenefitPartnerResponse.CreateBenefitPartnerResponseBuilder createBenefitPartnerResponse = CreateBenefitPartnerResponse.builder();

        createBenefitPartnerResponse.id( benefitPartner.getId() );
        createBenefitPartnerResponse.businessName( benefitPartner.getBusinessName() );
        createBenefitPartnerResponse.ceoName( benefitPartner.getCeoName() );
        createBenefitPartnerResponse.category( benefitPartner.getCategory() );
        createBenefitPartnerResponse.status( benefitPartner.getStatus() );
        createBenefitPartnerResponse.createdAt( benefitPartner.getCreatedAt() );

        return createBenefitPartnerResponse.build();
    }

    @Override
    public BenefitPartnerDetailResponse toDetailDto(BenefitPartner benefitPartner) {
        if ( benefitPartner == null ) {
            return null;
        }

        BenefitPartnerDetailResponse.BenefitPartnerDetailResponseBuilder benefitPartnerDetailResponse = BenefitPartnerDetailResponse.builder();

        benefitPartnerDetailResponse.id( benefitPartner.getId() );
        benefitPartnerDetailResponse.businessName( benefitPartner.getBusinessName() );
        benefitPartnerDetailResponse.ceoName( benefitPartner.getCeoName() );
        benefitPartnerDetailResponse.category( benefitPartner.getCategory() );
        benefitPartnerDetailResponse.address( benefitPartner.getAddress() );
        benefitPartnerDetailResponse.contact( benefitPartner.getContact() );
        benefitPartnerDetailResponse.benefit( benefitPartner.getBenefit() );
        benefitPartnerDetailResponse.hours( benefitPartner.getHours() );
        benefitPartnerDetailResponse.photo( benefitPartner.getPhoto() );
        benefitPartnerDetailResponse.status( benefitPartner.getStatus() );
        benefitPartnerDetailResponse.createdAt( benefitPartner.getCreatedAt() );
        benefitPartnerDetailResponse.modifiedAt( benefitPartner.getModifiedAt() );

        return benefitPartnerDetailResponse.build();
    }

    @Override
    public BenefitPartner toEntity(CreateBenefitPartnerRequest request) {
        if ( request == null ) {
            return null;
        }

        BenefitPartner.BenefitPartnerBuilder<?, ?> benefitPartner = BenefitPartner.builder();

        benefitPartner.businessName( request.getBusinessName() );
        benefitPartner.ceoName( request.getCeoName() );
        benefitPartner.category( request.getCategory() );
        benefitPartner.address( request.getAddress() );
        benefitPartner.contact( request.getContact() );
        benefitPartner.benefit( request.getBenefit() );
        benefitPartner.hours( request.getHours() );
        benefitPartner.photo( request.getPhoto() );

        return benefitPartner.build();
    }

    @Override
    public void updateEntity(UpdateBenefitPartnerRequest request, BenefitPartner benefitPartner) {
        if ( request == null ) {
            return;
        }

        benefitPartner.setBusinessName( request.getBusinessName() );
        benefitPartner.setCeoName( request.getCeoName() );
        benefitPartner.setCategory( request.getCategory() );
        benefitPartner.setAddress( request.getAddress() );
        benefitPartner.setContact( request.getContact() );
        benefitPartner.setBenefit( request.getBenefit() );
        benefitPartner.setHours( request.getHours() );
        benefitPartner.setPhoto( request.getPhoto() );
    }
}
