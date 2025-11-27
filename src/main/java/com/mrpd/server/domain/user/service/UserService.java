package com.mrpd.server.domain.user.service;


import com.mrpd.server.domain.user.dto.request.LoginRequest;
import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.response.UserCreateResponse;
import com.mrpd.server.domain.user.dto.response.UserListResponse;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.mapper.UserMapper;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.jwt.TokenService;
import com.mrpd.server.global.rsdata.RsData;
import com.sun.jdi.request.DuplicateRequestException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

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


    @Transactional
    public RsData<?> login(LoginRequest request, HttpServletResponse response){

        Optional<User> opUser = userRepository.findByAccountId(request.getAccountId());

        if(opUser.isEmpty()){
            throw new BusinessLogicException(ExceptionCode.USER_NOT_FOUND);
        }

        User user = opUser.get();

        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            throw new BusinessLogicException(ExceptionCode.INCORRECT_PASSWORD);
        }

        String accessToken = tokenService.makeAuthCookies(user,response);

        return new RsData<>("200","로그인하였습니다.");

    }

    public User findById(Long userId){
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));
    }

    public RsData<List<UserListResponse>> getUserList(){

        List<User> data = userRepository.findAll();

        List<UserListResponse> responses = data.stream().map(
                user -> UserListResponse.builder()
                        .nickName(user.getNickname())
                        .id(user.getId())
                        .email(user.getEmail())
                        .role(user.getRole().getValue())
                        .accountId(user.getAccountId())
                        .phoneNum(user.getPhone())
                        .createdAt(user.getCreatedAt())
                        .build()).toList();

        return new RsData<>("200","모든 유저를 조회했습니다.", responses);
    }

}
