package com.mrpd.server.domain.user.mapper;


import org.mapstruct.Qualifier;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * {@link PasswordEncoderMapper#encode(String)} 메서드를 식별하기 위한 커스텀 한정자(Qualifier) 어노테이션입니다.
 *
 * <p>MapStruct에서 DTO의 비밀번호 필드를 엔티티로 매핑할 때,
 * 일반적인 매핑이 아닌 비밀번호 암호화 로직을 수행하는 특정 메서드(encode)를
 * 사용하도록 지정(qualify)하기 위해 사용됩니다.</p>
 *
 * <p><b>주요 사용처:</b> {@link UserMapper}에서 {@code @Mapping(qualifiedBy = EncodedMapping.class)}와 같이 사용됩니다.</p>
 *
 * <p><b>RetentionPolicy.CLASS:</b> 이 어노테이션은 MapStruct 코드 생성기가 컴파일 타임에만 필요로 하므로,
 * 런타임까지 유지될 필요가 없습니다.</p>
 */
@Qualifier // MapStruct 또는 Spring에서 이 어노테이션을 한정자로 인식하도록 합니다.
@Target(ElementType.METHOD) // 이 어노테이션은 메서드에만 적용될 수 있습니다. (PasswordEncoderMapper의 encode 메서드)
@Retention(RetentionPolicy.CLASS) // 컴파일 타임에만 어노테이션 정보를 유지합니다.
public @interface EncodedMapping {
}