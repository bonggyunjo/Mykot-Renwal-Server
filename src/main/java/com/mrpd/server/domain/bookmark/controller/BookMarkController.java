package com.mrpd.server.domain.bookmark.controller;

import com.mrpd.server.domain.bookmark.service.BookMarkService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/post")
public class BookMarkController {

    private final BookMarkService bookMarkService;

    @PostMapping("/{postId}/bookmark")
    public RsData<?> createBookMark(@PathVariable("postId") Long postId, @CurrentUser SecurityUser securityUser){

        return bookMarkService.toggleBookMark(postId, securityUser.getId());
    }

}
