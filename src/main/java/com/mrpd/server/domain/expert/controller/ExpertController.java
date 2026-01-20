package com.mrpd.server.domain.expert.controller;

import com.mrpd.server.domain.expert.dto.request.CreateExpertRequest;
import com.mrpd.server.domain.expert.dto.request.UpdateExpertRequest;
import com.mrpd.server.domain.expert.dto.response.CreateExpertResponse;
import com.mrpd.server.domain.expert.dto.response.ExpertDetailResponse;
import com.mrpd.server.domain.expert.entity.Specialty;
import com.mrpd.server.domain.expert.entity.Visibility;
import com.mrpd.server.domain.expert.service.ExpertService;
import com.mrpd.server.global.rsdata.RsData;
import com.mrpd.server.global.security.CurrentUser;
import com.mrpd.server.global.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 전문가(Expert) 관련 API를 제공하는 컨트롤러 전문가 정보의 생성, 조회, 수정, 삭제 기능을 처리합니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "전문가", description = "전문가 정보 관리 API")
@RestController
@RequestMapping("/api/v1/expert")
@RequiredArgsConstructor
public class ExpertController {

    private final ExpertService expertService;

    /**
     * 새로운 전문가 정보를 생성합니다. 현재 로그인한 사용자를 전문가로 등록합니다.
     *
     * @param name 이름/상호명
     * @param email 이메일 주소
     * @param phone 전화번호
     * @param website 웹사이트 주소 (선택사항)
     * @param city 소재 지역
     * @param bio 소개/경력 내용
     * @param hours 영업 시간
     * @param timezone 시간대 정보
     * @param region 서비스 가능 지역대
     * @param meet 미팅 방식
     * @param policy 취소/환불/유의사항 정책
     * @param visibility 공개 여부 설정
     * @param specialty 전문 분야
     * @param documentImages 증명 서류 이미지 파일 목록 (선택사항)
     * @param user 현재 인증된 사용자 정보
     * @return 생성된 전문가 정보 응답 데이터
     */
    @Operation(summary = "전문가 정보 생성", description = "새로운 전문가 정보를 등록합니다. 현재 로그인한 사용자가 전문가로 등록됩니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "전문가 정보 생성 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                CreateExpertResponse.class))),
                @ApiResponse(responseCode = "400", description = "잘못된 요청 데이터"),
                @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
            })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> createExpert(
            @Parameter(description = "이름/상호명", required = true)
                    @RequestParam("name")
                    @NotBlank(message = "이름/상호명은 필수입니다.")
                    String name,
            @Parameter(description = "이메일 주소", required = true)
                    @RequestParam("email")
                    @NotBlank(message = "이메일은 필수입니다.")
                    @Email(message = "올바른 이메일 형식이 아닙니다.")
                    String email,
            @Parameter(description = "전화번호", required = true)
                    @RequestParam("phone")
                    @NotBlank(message = "전화번호는 필수입니다.")
                    String phone,
            @Parameter(description = "웹사이트 주소") @RequestParam(value = "website", required = false)
                    String website,
            @Parameter(description = "소재 지역", required = true)
                    @RequestParam("city")
                    @NotBlank(message = "소재 지역은 필수입니다.")
                    String city,
            @Parameter(description = "소개/경력 내용", required = true)
                    @RequestParam("bio")
                    @NotBlank(message = "소개/경력 내용은 필수입니다.")
                    String bio,
            @Parameter(description = "영업 시간", required = true)
                    @RequestParam("hours")
                    @NotBlank(message = "영업 시간은 필수입니다.")
                    String hours,
            @Parameter(description = "시간대 정보", required = true)
                    @RequestParam("timezone")
                    @NotBlank(message = "시간대 정보는 필수입니다.")
                    String timezone,
            @Parameter(description = "서비스 가능 지역대", required = true)
                    @RequestParam("region")
                    @NotBlank(message = "서비스 가능 지역대는 필수입니다.")
                    String region,
            @Parameter(description = "미팅 방식", required = true)
                    @RequestParam("meet")
                    @NotBlank(message = "미팅 방식은 필수입니다.")
                    String meet,
            @Parameter(description = "취소/환불/유의사항 정책", required = true)
                    @RequestParam("policy")
                    @NotBlank(message = "취소/환불/유의사항 정책은 필수입니다.")
                    String policy,
            @Parameter(description = "공개 여부 설정", required = true)
                    @RequestParam("visibility")
                    @NotNull(message = "공개 여부 설정은 필수입니다.")
                    Visibility visibility,
            @Parameter(description = "전문 분야", required = true)
                    @RequestParam("specialty")
                    @NotNull(message = "전문 분야는 필수입니다.")
                    Specialty specialty,
            @Parameter(description = "증명 서류 이미지 파일 목록 (선택사항)")
                    @RequestPart(value = "documentImages", required = false)
                    List<MultipartFile> documentImages,
            @CurrentUser SecurityUser user) {

        CreateExpertRequest request =
                CreateExpertRequest.builder()
                        .name(name)
                        .email(email)
                        .phone(phone)
                        .website(website)
                        .city(city)
                        .bio(bio)
                        .hours(hours)
                        .timezone(timezone)
                        .region(region)
                        .meet(meet)
                        .policy(policy)
                        .visibility(visibility)
                        .specialty(specialty)
                        .documentImages(documentImages)
                        .build();

        return expertService.createExpert(request, user.getId());
    }

    /**
     * 등록된 모든 전문가 정보를 조회합니다.
     *
     * @return 전문가 상세 정보 리스트
     */
    @Operation(summary = "전문가 목록 조회", description = "등록된 모든 전문가 정보를 조회합니다.")
    @ApiResponse(
            responseCode = "200",
            description = "전문가 목록 조회 성공",
            content = @Content(schema = @Schema(implementation = ExpertDetailResponse.class)))
    @GetMapping
    public RsData<?> getAllExperts() {
        return expertService.getAllExperts();
    }

    /**
     * 특정 전문가의 상세 정보를 조회합니다.
     *
     * @param expertId 조회할 전문가 ID
     * @return 전문가 상세 정보 응답 데이터
     */
    @Operation(summary = "전문가 상세 조회", description = "전문가 ID를 기준으로 상세 정보를 조회합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "전문가 정보 조회 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                ExpertDetailResponse.class))),
                @ApiResponse(responseCode = "404", description = "전문가 정보를 찾을 수 없음")
            })
    @GetMapping("/{expertId}")
    public RsData<?> getDetailOfExpert(
            @Parameter(description = "전문가 ID", required = true, example = "1")
                    @PathVariable("expertId")
                    Long expertId) {
        return expertService.getExpertDetail(expertId);
    }

    /**
     * 전문가 정보를 수정합니다.
     *
     * @param expertId 수정할 전문가 ID
     * @param name 이름/상호명 (선택사항)
     * @param email 이메일 주소 (선택사항)
     * @param phone 전화번호 (선택사항)
     * @param website 웹사이트 주소 (선택사항)
     * @param city 소재 지역 (선택사항)
     * @param bio 소개/경력 내용 (선택사항)
     * @param hours 영업 시간 (선택사항)
     * @param timezone 시간대 정보 (선택사항)
     * @param region 서비스 가능 지역대 (선택사항)
     * @param meet 미팅 방식 (선택사항)
     * @param policy 취소/환불/유의사항 정책 (선택사항)
     * @param visibility 공개 여부 설정 (선택사항)
     * @param specialty 전문 분야 (선택사항)
     * @param documentImages 증명 서류 이미지 파일 목록 (선택사항, 기존 이미지는 삭제됨)
     * @param user 현재 인증된 사용자 정보
     * @return 수정된 전문가 상세 정보
     */
    @Operation(summary = "전문가 정보 수정", description = "기존 전문가 정보의 내용을 수정합니다. 작성자만 수정 가능합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "전문가 정보 수정 성공",
                        content =
                                @Content(
                                        schema =
                                                @Schema(
                                                        implementation =
                                                                ExpertDetailResponse.class))),
                @ApiResponse(responseCode = "403", description = "작성자가 아님 (권한 없음)"),
                @ApiResponse(responseCode = "404", description = "전문가 정보를 찾을 수 없음")
            })
    @PutMapping(value = "/{expertId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RsData<?> updateExpert(
            @Parameter(description = "전문가 ID", required = true, example = "1")
                    @PathVariable("expertId")
                    Long expertId,
            @Parameter(description = "이름/상호명") @RequestPart(value = "name", required = false)
                    String name,
            @Parameter(description = "이메일 주소")
                    @RequestPart(value = "email", required = false)
                    @Email(message = "올바른 이메일 형식이 아닙니다.")
                    String email,
            @Parameter(description = "전화번호") @RequestPart(value = "phone", required = false)
                    String phone,
            @Parameter(description = "웹사이트 주소") @RequestPart(value = "website", required = false)
                    String website,
            @Parameter(description = "소재 지역") @RequestPart(value = "city", required = false)
                    String city,
            @Parameter(description = "소개/경력 내용") @RequestPart(value = "bio", required = false)
                    String bio,
            @Parameter(description = "영업 시간") @RequestPart(value = "hours", required = false)
                    String hours,
            @Parameter(description = "시간대 정보") @RequestPart(value = "timezone", required = false)
                    String timezone,
            @Parameter(description = "서비스 가능 지역대") @RequestPart(value = "region", required = false)
                    String region,
            @Parameter(description = "미팅 방식") @RequestPart(value = "meet", required = false)
                    String meet,
            @Parameter(description = "취소/환불/유의사항 정책")
                    @RequestPart(value = "policy", required = false)
                    String policy,
            @Parameter(description = "공개 여부 설정")
                    @RequestPart(value = "visibility", required = false)
                    Visibility visibility,
            @Parameter(description = "전문 분야") @RequestPart(value = "specialty", required = false)
                    Specialty specialty,
            @Parameter(description = "증명 서류 이미지 파일 목록 (선택사항, 기존 이미지는 삭제됨)")
                    @RequestPart(value = "documentImages", required = false)
                    List<MultipartFile> documentImages,
            @CurrentUser SecurityUser user) {

        UpdateExpertRequest request =
                UpdateExpertRequest.builder()
                        .name(name)
                        .email(email)
                        .phone(phone)
                        .website(website)
                        .city(city)
                        .bio(bio)
                        .hours(hours)
                        .timezone(timezone)
                        .region(region)
                        .meet(meet)
                        .policy(policy)
                        .visibility(visibility)
                        .specialty(specialty)
                        .documentImages(documentImages)
                        .build();

        return expertService.updateExpert(expertId, request, user.getId());
    }

    /**
     * 전문가 정보를 삭제합니다.
     *
     * @param expertId 삭제할 전문가 ID
     * @param user 현재 인증된 사용자 정보
     * @return 삭제 성공 응답
     */
    @Operation(summary = "전문가 정보 삭제", description = "기존 전문가 정보를 삭제합니다. 작성자만 삭제 가능합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "전문가 정보 삭제 성공"),
                @ApiResponse(responseCode = "403", description = "작성자가 아님 (권한 없음)"),
                @ApiResponse(responseCode = "404", description = "전문가 정보를 찾을 수 없음")
            })
    @DeleteMapping("/{expertId}")
    public RsData<?> deleteExpert(
            @Parameter(description = "전문가 ID", required = true, example = "1")
                    @PathVariable("expertId")
                    Long expertId,
            @CurrentUser SecurityUser user) {
        return expertService.deleteExpert(expertId, user.getId());
    }
}
