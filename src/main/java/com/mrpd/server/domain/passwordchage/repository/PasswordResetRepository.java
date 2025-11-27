package com.mrpd.server.domain.passwordchage.repository;

import com.mrpd.server.domain.passwordchage.entity.PasswordReset;
import com.mrpd.server.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PasswordResetRepository extends JpaRepository<PasswordReset, Long> {

    Optional<PasswordReset> findByTokenAndUsedFalse(String token);

    void deleteAllByUser(User user);
}

