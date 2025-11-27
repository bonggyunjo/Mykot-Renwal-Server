package com.mrpd.server.domain.expert.mapper;

import com.mrpd.server.domain.expert.dto.request.CreateExpertRequest;
import com.mrpd.server.domain.expert.dto.request.UpdateExpertRequest;
import com.mrpd.server.domain.expert.dto.response.CreateExpertResponse;
import com.mrpd.server.domain.expert.dto.response.ExpertDetailResponse;
import com.mrpd.server.domain.expert.entity.Expert;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * 전문가(Expert) 엔티티와 전문가 관련 DTO 간의 객체 매핑을 처리하는 MapStruct 인터페이스입니다.
 *
 * <p>전문가 정보 생성 요청(DTO)을 엔티티로 변환하거나, 엔티티를 응답(DTO)으로 변환하는 역할을 담당합니다.</p>
 */
@Mapper(componentModel = "spring")
public interface ExpertMapper {

    /**
     * Expert 엔티티를 CreateExpertResponse DTO로 변환합니다.
     *
     * <p>데이터베이스에서 조회된 전문가 엔티티 정보를 클라이언트 응답용 DTO로 매핑합니다.</p>
     *
     * @param expert 변환할 전문가 엔티티 객체
     * @return 변환된 {@link CreateExpertResponse} DTO 객체
     */
    CreateExpertResponse toCreateExpertDto(Expert expert);

    /**
     * Expert 엔티티를 ExpertDetailResponse DTO로 변환합니다.
     *
     * @param expert 변환할 전문가 엔티티
     * @return 상세 응답 DTO
     */
    ExpertDetailResponse toDetailDto(Expert expert);

    /**
     * CreateExpertRequest DTO를 Expert 엔티티로 변환합니다.
     *
     * <p>클라이언트의 전문가 정보 생성 요청 DTO를 데이터베이스 저장용 엔티티로 매핑합니다.
     * user 필드는 ExpertService에서 별도로 설정해야 하므로 매핑에서 제외합니다.</p>
     *
     * @param request 전문가 정보 생성 요청 정보를 담은 {@link CreateExpertRequest} DTO
     * @return {@link Expert} 엔티티 객체 (user 필드는 제외)
     */
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "documentImages", ignore = true)
    Expert toEntity(CreateExpertRequest request);

    /**
     * UpdateExpertRequest DTO의 값을 기존 Expert 엔티티에 병합합니다.
     *
     * @param request 수정 요청 DTO
     * @param expert 수정할 전문가 엔티티
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "documentImages", ignore = true)
    void updateEntity(UpdateExpertRequest request, @MappingTarget Expert expert);
}
