package com.mrpd.server.domain.user.mapper;


import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.request.UserUpdateRequest;
import com.mrpd.server.domain.user.dto.response.UserCreateResponse;
import com.mrpd.server.domain.user.entity.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * 사용자(User) 엔티티와 사용자 관련 DTO 간의 객체 매핑을 처리하는 MapStruct 인터페이스입니다.
 *
 * <p>회원 가입 요청(DTO)을 엔티티로 변환하거나, 엔티티를 응답(DTO)으로 변환하는 역할을 담당합니다.
 * {@link PasswordEncoderMapper}를 사용하여 비밀번호 암호화 로직을 통합합니다.</p>
 */
@Mapper(componentModel = "spring",
        //  PasswordEncoder.class가 아닌, 헬퍼 빈을 사용
        uses = PasswordEncoderMapper.class)
public interface UserMapper {

    /**
     * User 엔티티를 UserCreateResponse DTO로 변환합니다.
     *
     * <p>데이터베이스에서 조회된 사용자 엔티티 정보를 클라이언트 응답용 DTO로 매핑합니다.</p>
     *
     * @param user 변환할 사용자 엔티티 객체
     * @return 변환된 {@link UserCreateResponse} DTO 객체
     */
    UserCreateResponse toUserCreateDto(User user);


    /**
     * UserCreateRequest DTO를 User 엔티티로 변환합니다.
     *
     * <p>1. 클라이언트의 회원 가입 요청 DTO를 데이터베이스 저장용 엔티티로 매핑합니다.<br>
     * 2. {@link Mapping} 어노테이션과 {@link EncodedMapping}을 통해 'password' 필드는
     * {@link PasswordEncoderMapper}에 의해 암호화되어 엔티티에 설정됩니다.</p>
     *
     * @param request 회원 가입 요청 정보를 담은 {@link UserCreateRequest} DTO
     * @return 'password'가 암호화된 {@link User} 엔티티 객체
     */
    @Mapping(target = "password", source = "password",
            qualifiedBy = EncodedMapping.class)
    User toEntity(UserCreateRequest request);

    /**
     * 사용자 수정 요청 값을 기존 엔티티에 병합합니다.
     *
     * @param request 수정 요청 DTO
     * @param user 갱신할 사용자 엔티티
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserFromRequest(UserUpdateRequest request, @MappingTarget User user);


}