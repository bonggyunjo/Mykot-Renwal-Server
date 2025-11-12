package com.mrpd.server.domain.postcomment.dto.response;

import lombok.Builder;
import lombok.Setter;

@Setter
@Builder
public class CreateCommentResponse {

    private Long id;
    private String userNickName;
    private String comment;

}
