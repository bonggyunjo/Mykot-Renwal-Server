package com.mrpd.server.config;

import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User member =
                memberRepository
                        .findByEmail(username)
                        .orElseThrow(
                                () -> new UsernameNotFoundException("User not found: " + username));

        return org.springframework.security.core.userdetails.User.builder()
                .username(member.getEmail())
                .password(
                        member.getPassword() != null
                                ? member.getPassword()
                                : "{noop}social-login-user")
                .roles(member.getRoles().stream().map(Role::name).toArray(String[]::new))
                .build();
    }
}
