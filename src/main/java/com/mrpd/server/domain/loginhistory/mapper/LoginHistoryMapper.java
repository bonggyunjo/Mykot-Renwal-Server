package com.mrpd.server.domain.loginhistory.mapper;

import com.mrpd.server.domain.loginhistory.dto.LoginHistoryPageResponse;
import com.mrpd.server.domain.loginhistory.dto.LoginHistoryResponse;
import com.mrpd.server.domain.loginhistory.entity.LoginHistory;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 로그인 이력 엔티티와 DTO 간 변환을 담당하는 MapStruct 매퍼입니다.
 */
@Mapper(componentModel = "spring")
public interface LoginHistoryMapper {

    /**
     * 로그인 이력 엔티티를 응답 DTO로 변환합니다.
     *
     * @param history 변환할 로그인 이력 엔티티
     * @return 변환된 응답 DTO
     */
    LoginHistoryResponse toResponse(LoginHistory history);

    /**
     * 로그인 이력 엔티티 리스트를 응답 DTO 리스트로 변환합니다.
     *
     * @param histories 변환할 로그인 이력 엔티티 목록
     * @return 변환된 응답 DTO 목록
     */
    List<LoginHistoryResponse> toResponseList(List<LoginHistory> histories);

    /**
     * 로그인 이력 페이지 엔티티를 응답 DTO로 변환합니다.
     *
     * @param historyPage 변환할 로그인 이력 페이지
     * @return 변환된 페이지 응답 DTO
     */
    default LoginHistoryPageResponse toPageResponse(Page<LoginHistory> historyPage) {
        if (historyPage == null) {
            return null;
        }

        return LoginHistoryPageResponse.builder()
                .histories(toResponseList(historyPage.getContent()))
                .currentPage(historyPage.getNumber() + 1)
                .totalPages(historyPage.getTotalPages())
                .totalElements(historyPage.getTotalElements())
                .first(historyPage.isFirst())
                .last(historyPage.isLast())
                .build();
    }
}


