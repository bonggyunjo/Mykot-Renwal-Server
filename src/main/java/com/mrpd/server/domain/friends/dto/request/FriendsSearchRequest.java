package com.mrpd.server.domain.friends.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FriendsSearchRequest {
    private String sort = "latest";
    private String keyword;
    private String category;
    private String budget = "ALL";
    private String who = "ALL";
    private String craving = "ALL";
    private String check = "ALL";
    private String type = "ALL";
    private String item = "ALL";
    private String vibe = "ALL";
    private String goal = "ALL";
    private String trip = "ALL";
    private String location = "ALL";

}
