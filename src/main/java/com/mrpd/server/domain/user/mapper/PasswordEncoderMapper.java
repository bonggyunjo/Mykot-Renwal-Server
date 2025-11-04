package com.mrpd.server.domain.user.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * MapStruct와 Spring Security의 PasswordEncoder를 연결하는 헬퍼 클래스입니다.
 *
 * <p>이 클래스는 Spring Bean으로 등록되어 {@link PasswordEncoder}를 주입받습니다.
 * MapStruct 매퍼에서 {@link EncodedMapping} 어노테이션과 함께 사용하여, DTO의 평문 비밀번호를
 * 엔티티로 변환하는 과정에서 자동으로 암호화된 비밀번호를 생성할 수 있도록 돕습니다.</p>
 */
@Component // 이 클래스 자체를 Spring Bean으로 등록
@RequiredArgsConstructor
public class PasswordEncoderMapper {

    private final PasswordEncoder passwordEncoder;

    /**
     * 전달된 문자열(비밀번호)을 Spring Security의 PasswordEncoder를 사용하여 암호화합니다.
     *
     * <p>이 메서드는 {@link EncodedMapping} 어노테이션이 지정된 한정자(qualifier)로서,
     * MapStruct가 특정 필드(예: 'password')를 매핑할 때 이 암호화 로직을 사용하도록 지정합니다.
     * 입력값이 null일 경우, null을 그대로 반환합니다.</p>
     *
     * @param value 암호화할 평문 문자열 (주로 비밀번호)
     * @return 암호화된 문자열
     */
    @EncodedMapping //  이 메서드가 한정자를 구현함을 명시
    public String encode(String value) {
        if (value == null) {
            return null;
        }
        return passwordEncoder.encode(value);
    }
}