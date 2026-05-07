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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

    @Operation(summary = "통합 검색 실행", description = "키워드를 입력받아 페이징 처리된 검색 결과를 반환합니다.")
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
    public RsData<Page<SearchResponse>> search(
            @Parameter(description = "검색어 (제목, 내용, 태그 포함)", required = true, example = "부산 맛집")
                    @RequestParam(name = "keyword")
                    String keyword,
            @Parameter(
                            description = "특정 도메인만 필터링 (POST, ROUTE, SUPPORTER, FRIENDS)",
                            required = false)
                    @RequestParam(name = "domainType", required = false)
                    String domainType,
            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
                    @RequestParam(name = "page", defaultValue = "0")
                    int page,
            @Parameter(description = "페이지 크기", example = "10")
                    @RequestParam(name = "size", defaultValue = "10")
                    int size) {

        String safeKeyword = keyword.replaceAll("[+\\-><~*\"@]", " ").trim();

        if (safeKeyword.isEmpty()) {
            return new RsData<>("200", "유효한 검색어가 없습니다.", Page.empty());
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<IntegratedSearch> searchResults;

        if (domainType != null && !domainType.trim().isEmpty()) {
            searchResults =
                    integratedSearchRepository.searchByKeywordAndDomainType(
                            safeKeyword, domainType.toUpperCase(), pageable);
        } else {
            searchResults = integratedSearchRepository.searchByKeyword(safeKeyword, pageable);
        }

        Page<SearchResponse> response =
                searchResults.map(
                        res ->
                                SearchResponse.builder()
                                        .domainType(res.getDomainType())
                                        .domainId(res.getDomainId())
                                        .title(res.getTitle())
                                        .content(res.getContent())
                                        .tags(res.getTags())
                                        .imageUrl(res.getImageUrl())
                                        .createdAt(res.getCreatedAt())
                                        .build());

        return new RsData<>("200", "검색이 완료되었습니다.", response);
    }
}
