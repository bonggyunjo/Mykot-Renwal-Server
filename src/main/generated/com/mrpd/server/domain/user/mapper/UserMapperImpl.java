package com.mrpd.server.domain.user.mapper;

import com.mrpd.server.domain.user.dto.request.UserCreateRequest;
import com.mrpd.server.domain.user.dto.response.UserCreateResponse;
import com.mrpd.server.domain.user.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-25T10:53:55+0900",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Oracle Corporation)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Autowired
    private PasswordEncoderMapper passwordEncoderMapper;

    @Override
    public UserCreateResponse toUserCreateDto(User user) {
        if ( user == null ) {
            return null;
        }

        UserCreateResponse.UserCreateResponseBuilder userCreateResponse = UserCreateResponse.builder();

        userCreateResponse.accountId( user.getAccountId() );
        userCreateResponse.nickname( user.getNickname() );

        return userCreateResponse.build();
    }

    @Override
    public User toEntity(UserCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        User.UserBuilder<?, ?> user = User.builder();

        user.password( passwordEncoderMapper.encode( request.getPassword() ) );
        user.accountId( request.getAccountId() );
        user.nickname( request.getNickname() );
        user.email( request.getEmail() );
        user.phone( request.getPhone() );

        return user.build();
    }
}
