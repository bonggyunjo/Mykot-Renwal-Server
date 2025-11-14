package com.mrpd.server.domain.image.controller;

import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;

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

    /**
     * 이미지 파일을 제공합니다.
     *
     * @param year 년도 (예: 2024)
     * @param month 월 (예: 01)
     * @param filename 파일명 (예: uuid_filename.jpg)
     * @return 이미지 파일
     */
    @GetMapping("/images/{year}/{month}/{filename:.+}")
    public ResponseEntity<Resource> getImage(
            @PathVariable String year,
            @PathVariable String month,
            @PathVariable String filename) {
        return getFile(year, month, filename, imageUploadPath, true);
    }

    /**
     * 동영상 파일을 제공합니다.
     *
     * @param year 년도 (예: 2024)
     * @param month 월 (예: 01)
     * @param filename 파일명 (예: uuid_filename.mp4)
     * @return 동영상 파일
     */
    @GetMapping("/videos/{year}/{month}/{filename:.+}")
    public ResponseEntity<Resource> getVideo(
            @PathVariable String year,
            @PathVariable String month,
            @PathVariable String filename) {
        return getFile(year, month, filename, videoUploadPath, false);
    }

    /**
     * 파일을 제공합니다.
     */
    private ResponseEntity<Resource> getFile(String year, String month, String filename, String basePath, boolean isImage) {
        try {
            // 경로 조작 방지: filename에 ../ 등이 포함되어 있으면 차단
            if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
                throw new BusinessLogicException(ExceptionCode.FILE_NAME_INVALID);
            }

            // 파일 경로 생성
            Path filePath = Paths.get(basePath, year, month, filename);

            Resource resource = new FileSystemResource(filePath);

            if (!resource.exists() || !resource.isReadable()) {
                throw new BusinessLogicException(ExceptionCode.FILE_NOT_FOUND);
            }

            // Content-Type 결정
            MediaType mediaType = determineMediaType(filename, isImage);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .body(resource);

        } catch (BusinessLogicException e) {
            throw e;
        } catch (Exception e) {
            log.error("파일 제공 실패: {}", e.getMessage(), e);
            throw new BusinessLogicException(ExceptionCode.FILE_NOT_FOUND);
        }
    }

    /**
     * 파일 확장자에 따라 Content-Type을 결정합니다.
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
                case "mp4" -> MediaType.parseMediaType("video/mp4");
                case "avi" -> MediaType.parseMediaType("video/x-msvideo");
                case "mov" -> MediaType.parseMediaType("video/quicktime");
                case "webm" -> MediaType.parseMediaType("video/webm");
                default -> MediaType.APPLICATION_OCTET_STREAM;
            };
        }
    }
}