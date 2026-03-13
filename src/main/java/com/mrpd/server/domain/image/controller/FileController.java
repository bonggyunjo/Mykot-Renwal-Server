package com.mrpd.server.domain.image.controller;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.file.Path;
import java.nio.file.Paths;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 파일 제공 컨트롤러 게시글에 첨부된 이미지 및 동영상 파일을 HTTP로 제공합니다. 클라이언트는 게시글 조회 API에서 받은 URL을 통해 파일에 접근할 수 있습니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Tag(name = "파일", description = "이미지 및 동영상 파일 제공 API")
@Slf4j
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @Value("${file.upload.post.image}")
    private String imageUploadPath;

    @Value("${file.upload.post.video}")
    private String videoUploadPath;

    @Value("${file.upload.expert.document}")
    private String expertDocumentUploadPath;

    @Value("${file.upload.user.profile}")
    private String profileUploadPath;

    @Value("${file.upload.popup.image}")
    private String popupUploadPath;

    /**
     * 이미지 파일을 제공합니다. 게시글 조회 API에서 받은 imageUrls의 URL을 통해 접근할 수 있습니다.
     *
     * @param year 년도 (예: 2024)
     * @param month 월 (예: 01)
     * @param filename 파일명 (예: uuid_filename.jpg)
     * @return 이미지 파일 (Content-Type: image/jpeg, image/png 등)
     * @throws BusinessLogicException 파일을 찾을 수 없거나 경로 조작 시도 시
     */
    @Operation(
            summary = "이미지 파일 조회",
            description = "게시글에 첨부된 이미지 파일을 조회합니다. 게시글 조회 API에서 받은 imageUrls의 URL을 통해 접근할 수 있습니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "이미지 파일 조회 성공"),
                @ApiResponse(responseCode = "404", description = "파일을 찾을 수 없음"),
                @ApiResponse(responseCode = "400", description = "잘못된 파일 경로 또는 파일명")
            })
    @GetMapping("/images/{year}/{month}/{filename:.+}")
    public ResponseEntity<Resource> getImage(
            @Parameter(description = "년도", required = true, example = "2024") @PathVariable
                    String year,
            @Parameter(description = "월", required = true, example = "01") @PathVariable
                    String month,
            @Parameter(description = "파일명", required = true, example = "uuid_filename.jpg")
                    @PathVariable
                    String filename) {
        return getFile(year, month, filename, imageUploadPath, true);
    }

    /**
     * 동영상 파일을 제공합니다. 게시글 조회 API에서 받은 videoUrls의 URL을 통해 접근할 수 있습니다.
     *
     * @param year 년도 (예: 2024)
     * @param month 월 (예: 01)
     * @param filename 파일명 (예: uuid_filename.mp4)
     * @return 동영상 파일 (Content-Type: video/mp4 등)
     * @throws BusinessLogicException 파일을 찾을 수 없거나 경로 조작 시도 시
     */
    @Operation(
            summary = "동영상 파일 조회",
            description = "게시글에 첨부된 동영상 파일을 조회합니다. 게시글 조회 API에서 받은 videoUrls의 URL을 통해 접근할 수 있습니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "동영상 파일 조회 성공"),
                @ApiResponse(responseCode = "404", description = "파일을 찾을 수 없음"),
                @ApiResponse(responseCode = "400", description = "잘못된 파일 경로 또는 파일명")
            })
    @GetMapping("/videos/{year}/{month}/{filename:.+}")
    public ResponseEntity<Resource> getVideo(
            @Parameter(description = "년도", required = true, example = "2024") @PathVariable
                    String year,
            @Parameter(description = "월", required = true, example = "01") @PathVariable
                    String month,
            @Parameter(description = "파일명", required = true, example = "uuid_filename.mp4")
                    @PathVariable
                    String filename) {
        return getFile(year, month, filename, videoUploadPath, false);
    }

    /**
     * 전문가 증빙 이미지 파일을 제공합니다.
     *
     * @param year 년도
     * @param month 월
     * @param filename 파일명
     * @return 이미지 파일
     */
    @Operation(summary = "전문가 증빙 이미지 조회", description = "전문가 등록 시 업로드한 증빙 이미지를 제공합니다.")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "증빙 이미지 조회 성공"),
                @ApiResponse(responseCode = "404", description = "파일을 찾을 수 없음"),
                @ApiResponse(responseCode = "400", description = "잘못된 파일 경로 또는 파일명")
            })
    @GetMapping("/expert-documents/{year}/{month}/{filename:.+}")
    public ResponseEntity<Resource> getExpertDocument(
            @PathVariable String year, @PathVariable String month, @PathVariable String filename) {
        return getFile(year, month, filename, expertDocumentUploadPath, false);
    }

    /**
     * 사용자 프로필 이미지 파일을 제공합니다. account_id를 파일명으로 사용하는 프로필 이미지를 제공합니다.
     *
     * @param filename 파일명 (account_id.확장자 형식, 예: user123.jpg)
     * @return 이미지 파일
     */
    @Operation(summary = "프로필 이미지 조회", description = "사용자 프로필 이미지를 조회합니다.")
    @GetMapping({"/user/profile/{year}/{month}/{filename:.+}", "/user/profile/{filename:.+}"})
    public ResponseEntity<Resource> getProfileImage(
            @PathVariable(required = false) String year,
            @PathVariable(required = false) String month,
            @PathVariable String filename) {
        
        if (year != null && month != null) {
            return getFile(year, month, filename, profileUploadPath, true);
        }
        return getProfileFile(filename);
    }

    /**
     * 팝업 이미지 파일을 제공합니다.
     */
    @Operation(summary = "팝업 이미지 조회", description = "등록된 팝업 이미지를 조회합니다.")
    @GetMapping({"/popup/{year}/{month}/{filename:.+}", "/popup/{filename:.+}"})
    public ResponseEntity<Resource> getPopupImage(
            @PathVariable(required = false) String year,
            @PathVariable(required = false) String month,
            @PathVariable String filename) {
        
        if (year != null && month != null) {
            return getFile(year, month, filename, popupUploadPath, true);
        }
        return getFile("", "", filename, popupUploadPath, true);
    }

    /**
     * 파일을 제공합니다. 경로 조작 방지 및 파일 존재 여부를 확인한 후 파일을 반환합니다.
     *
     * @param year 년도
     * @param month 월
     * @param filename 파일명
     * @param basePath 기본 저장 경로
     * @param isImage 이미지인지 동영상인지 여부
     * @return 파일 리소스
     * @throws BusinessLogicException 파일을 찾을 수 없거나 경로 조작 시도 시
     */
    private ResponseEntity<Resource> getFile(
            String year, String month, String filename, String basePath, boolean isImage) {
        try {
            if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
                throw new BusinessLogicException(ExceptionCode.FILE_NAME_INVALID);
            }

            Path filePath = Paths.get(basePath, year, month, filename);

            Resource resource = new FileSystemResource(filePath);

            if (!resource.exists() || !resource.isReadable()) {
                throw new BusinessLogicException(ExceptionCode.FILE_NOT_FOUND);
            }

            String encodedFileName =
                    org.springframework.web.util.UriUtils.encode(
                            filename, java.nio.charset.StandardCharsets.UTF_8);

            MediaType mediaType = determineMediaType(filename, isImage);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + encodedFileName + "\"")
                    .body(resource);

        } catch (BusinessLogicException e) {
            throw e;
        } catch (Exception e) {
            log.error("파일 제공 실패: {}", e.getMessage(), e);
            throw new BusinessLogicException(ExceptionCode.FILE_NOT_FOUND);
        }
    }

    /**
     * 프로필 이미지 파일을 제공합니다. account_id를 파일명으로 사용하는 프로필 이미지는 year/month 구조 없이 직접 제공합니다.
     *
     * @param filename 파일명 (account_id.확장자)
     * @return 파일 리소스
     * @throws BusinessLogicException 파일을 찾을 수 없거나 경로 조작 시도 시
     */
    private ResponseEntity<Resource> getProfileFile(String filename) {
        try {
            if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
                throw new BusinessLogicException(ExceptionCode.FILE_NAME_INVALID);
            }

            Path filePath = Paths.get(profileUploadPath, filename);

            Resource resource = new FileSystemResource(filePath);

            if (!resource.exists() || !resource.isReadable()) {
                throw new BusinessLogicException(ExceptionCode.FILE_NOT_FOUND);
            }

            String encodedFileName =
                    org.springframework.web.util.UriUtils.encode(
                            filename, java.nio.charset.StandardCharsets.UTF_8);

            MediaType mediaType = determineMediaType(filename, true);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + encodedFileName + "\"")
                    .body(resource);

        } catch (BusinessLogicException e) {
            throw e;
        } catch (Exception e) {
            log.error("프로필 이미지 제공 실패: {}", e.getMessage(), e);
            throw new BusinessLogicException(ExceptionCode.FILE_NOT_FOUND);
        }
    }

    /**
     * 파일 확장자에 따라 적절한 Content-Type을 결정합니다.
     *
     * @param filename 파일명
     * @param isImage 이미지인지 동영상인지 여부
     * @return MediaType
     */
    private MediaType determineMediaType(String filename, boolean isImage) {
        String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();

        if (isImage) {
            return switch (extension) {
                case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
                case "png" -> MediaType.IMAGE_PNG;
                case "gif" -> MediaType.IMAGE_GIF;
                case "webp" -> MediaType.parseMediaType("image/webp");
                case "bmp" -> MediaType.parseMediaType("image/bmp");
                default -> MediaType.APPLICATION_OCTET_STREAM;
            };
        } else {
            return switch (extension) {
                case "pdf" -> MediaType.APPLICATION_PDF;
                case "mp4" -> MediaType.parseMediaType("video/mp4");
                case "avi" -> MediaType.parseMediaType("video/x-msvideo");
                case "mov" -> MediaType.parseMediaType("video/quicktime");
                case "webm" -> MediaType.parseMediaType("video/webm");
                default -> MediaType.APPLICATION_OCTET_STREAM;
            };
        }
    }
}
