package com.mrpd.server.domain.user.service;


import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.response.UserCreateResponse;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.mapper.UserMapper;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.rsdata.RsData;
import com.sun.jdi.request.DuplicateRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RsData<?> createUser(UserCreateRequest request){

        Optional<User> checkedUser = userRepository.findByAccountId(request.getAccountId());
        if(!checkedUser.isEmpty()){
            // 임시 중복 예외처리
            throw new DuplicateRequestException("중복되는 코드입니다.");
        }

        User user = userMapper.toEntity(request);

        User saveUser = userRepository.save(user);

        return new RsData<>("200", "성공적으로 회원가입이 완료되었습니다.", userMapper.toUserCreateDto(saveUser));
    }



}
