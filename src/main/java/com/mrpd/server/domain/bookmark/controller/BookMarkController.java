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

/**
 * 북마크(BookMark) 관련 HTTP 요청을 처리하는 컨트롤러 클래스
 * 게시글에 대한 북마크 추가/취소 기능을 제공합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/post")
public class BookMarkController {

    private final BookMarkService bookMarkService;

    /**
     * 게시글 북마크 토글 API
     * 
     * 특정 게시글에 대한 북마크를 추가하거나 취소합니다.
     * 이미 북마크가 있는 경우 취소하고, 없는 경우 추가합니다.
     * 취소된 북마크가 있는 경우 다시 활성화합니다.
     *
     * @param postId 북마크할 게시글의 ID
     * @param securityUser 현재 로그인한 사용자 정보 (JWT 토큰에서 자동 주입)
     * @return 북마크 추가/취소 결과 응답
     */
    @PostMapping("/{postId}/bookmark")
    public RsData<?> createBookMark(@PathVariable("postId") Long postId, @CurrentUser SecurityUser securityUser){

        return bookMarkService.toggleBookMark(postId, securityUser.getId());
    }

}
