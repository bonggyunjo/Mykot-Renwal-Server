package com.mrpd.server.domain.user.repository;

import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 사용자 엔티티에 대한 데이터베이스 접근을 처리하는 리포지토리 인터페이스 JPA를 통해 사용자 정보의 기본 CRUD 작업을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Refresh Token으로 사용자를 조회합니다.
     *
     * @param refreshToken 조회할 Refresh Token
     * @return 해당 Refresh Token을 가진 사용자 (Optional)
     */
    Optional<User> findByRefreshToken(String refreshToken);

    Optional<User> findByAccountId(String accountId);

    Optional<User> findByEmail(String email);

    // 아이디 존재 여부 확인
    boolean existsByAccountId(String accountId);

    // 이미 존재하는 이메일이지 확인
    boolean existsByEmail(String email);

    // 이미 존재하는 닉네임인지 확인
    boolean existsByNickname(String nickname);

    /**
     * 역할별 사용자 수를 조회합니다.
     *
     * @param role 조회할 역할
     * @return 해당 역할의 사용자 수
     */
    long countByRolesContaining(Role role);

    // 사용자 가입자 수(일간,월간,연간 및 7일 가입자 추이)
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // 사용자 가입 일자에 대한 상세 정보 확인
    List<User> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);
}
