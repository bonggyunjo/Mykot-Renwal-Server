package com.mrpd.server.domain.admin.service;

import com.mrpd.server.domain.user.service.UserService;
import com.mrpd.server.global.rsdata.RsData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserService userService;

    public RsData<?> getUserList(){
        return userService.getUserList();
    }
}
