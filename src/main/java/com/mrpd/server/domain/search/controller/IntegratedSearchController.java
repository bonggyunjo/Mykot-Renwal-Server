package com.mrpd.server.domain.search.controller;

import com.mrpd.server.domain.search.dto.SearchResponse;
import com.mrpd.server.domain.search.entity.IntegratedSearch;
import com.mrpd.server.domain.search.repository.IntegratedSearchRepository;
import com.mrpd.server.global.rsdata.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "통합 검색", description = "전체 서비스 통합 검색 API")
@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class IntegratedSearchController {
    private final IntegratedSearchRepository integratedSearchRepository;

    @Operation(summary = "통합 검색 실행", description = "키워드를 입력받아 게시글, 루트, 서포터 등 서비스 내 모든 데이터를 검색합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "검색 성공",
                        content =
                                @Content(schema = @Schema(implementation = SearchResponse.class))),
                @ApiResponse(responseCode = "400", description = "잘못된 검색 요청")
            })
    @GetMapping
    public RsData<List<SearchResponse>> search(
            @Parameter(description = "검색어 (제목, 내용, 태그 포함)", required = true, example = "부산 맛집")
                    @RequestParam(name = "keyword")
                    String keyword) {

        List<IntegratedSearch> searchResults = integratedSearchRepository.searchByKeyword(keyword);

        List<SearchResponse> response =
                searchResults.stream()
                        .map(
                                res ->
                                        SearchResponse.builder()
                                                .domainType(res.getDomainType())
                                                .domainId(res.getDomainId())
                                                .title(res.getTitle())
                                                .content(res.getContent())
                                                .tags(res.getTags())
                                                .imageUrl(res.getImageUrl())
                                                .createdAt(res.getCreatedAt())
                                                .build())
                        .toList();

        return new RsData<>("200", "검색이 완료되었습니다.", response);
    }
}
