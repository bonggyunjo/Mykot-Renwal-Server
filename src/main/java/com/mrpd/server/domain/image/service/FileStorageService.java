package com.mrpd.server.domain.image.service;

import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 파일 저장 및 관리 서비스
 * 게시글에 첨부되는 이미지 및 동영상 파일의 저장, 삭제, URL 변환 기능을 제공합니다.
 * 파일은 날짜별 디렉토리(YYYY/MM)에 UUID를 포함한 고유한 파일명으로 저장됩니다.
 *
 * @author MRPD Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    @Value("${file.upload.post.image}")
    private String imageUploadPath;

    @Value("${file.upload.post.video}")
    private String videoUploadPath;

    @Value("${file.upload.user.profile}")
    private String profileUploadPath;

    @Value("${file.upload.expert.document}")
    private String expertDocumentUploadPath;

    @Value("${server.port:8090}")
    private String serverPort;

    @Value("${server.address:localhost}")
    private String serverAddress;


    // 허용되는 이미지 확장자
    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = List.of(
            "jpg", "jpeg", "png", "gif", "webp", "bmp"
    );

    // 허용되는 동영상 확장자
    private static final List<String> ALLOWED_VIDEO_EXTENSIONS = List.of(
            "mp4", "avi", "mov", "wmv", "flv", "webm", "mkv"
    );

    // 최대 파일 크기 (10MB)
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    /**
     * 이미지 파일을 저장합니다.
     *
     * @param file 업로드할 이미지 파일
     * @return 저장된 파일의 상대 경로
     * @throws BusinessLogicException 파일 검증 실패 시
     */
    public String saveImage(MultipartFile file) {
        return saveImage(file, imageUploadPath);
    }

    private String saveImage(MultipartFile file, String basePath) {
        validateFile(file, ALLOWED_IMAGE_EXTENSIONS, "이미지");
        return saveFile(file, basePath);
    }

    /**
     * 프로필 이미지를 저장합니다.
     *
     * @param file 업로드할 프로필 이미지 파일
     * @return 저장된 파일의 상대 경로
     */
    public String saveProfileImage(MultipartFile file) {
        validateFile(file, ALLOWED_IMAGE_EXTENSIONS, "이미지");
        return saveFile(file, profileUploadPath);
    }

    /**
     * 프로필 이미지를 account_id를 파일명으로 사용하여 저장합니다.
     * upload/user/profile 경로에 account_id를 파일명으로 저장합니다.
     *
     * @param file 업로드할 프로필 이미지 파일
     * @param accountId 사용자 계정 ID (파일명으로 사용)
     * @return 저장된 파일의 상대 경로 (account_id.확장자)
     */
    public String saveProfileImageByAccountId(MultipartFile file, String accountId) {
        validateFile(file, ALLOWED_IMAGE_EXTENSIONS, "이미지");
        
        try {
            // 디렉토리 경로 설정
            Path directory = Paths.get(profileUploadPath);
            
            // 디렉토리가 없으면 생성
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
            }
            
            // 파일 확장자 추출
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            
            // 파일명: account_id.확장자
            String filename = sanitizeAccountId(accountId) + "." + extension;
            
            // 파일 저장
            Path filePath = directory.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            // 상대 경로 반환 (파일명만 반환)
            return filename;
            
        } catch (IOException e) {
            log.error("프로필 이미지 저장 실패: {}", e.getMessage(), e);
            throw new BusinessLogicException(ExceptionCode.FILE_SAVE_FAILED);
        }
    }

    /**
     * account_id에서 위험한 문자를 제거합니다.
     */
    private String sanitizeAccountId(String accountId) {
        if (accountId == null || accountId.isEmpty()) {
            throw new BusinessLogicException(ExceptionCode.FILE_NAME_INVALID);
        }
        // 경로 조작 방지를 위한 문자 제거
        return accountId.replaceAll("[^a-zA-Z0-9가-힣._-]", "_");
    }

    /**
     * 동영상 파일을 저장합니다.
     *
     * @param file 업로드할 동영상 파일
     * @return 저장된 파일의 상대 경로
     * @throws BusinessLogicException 파일 검증 실패 시
     */
    public String saveVideo(MultipartFile file) {
        validateFile(file, ALLOWED_VIDEO_EXTENSIONS, "동영상");
        return saveFile(file, videoUploadPath);
    }

    /**
     * 여러 이미지 파일을 저장합니다.
     *
     * @param files 업로드할 이미지 파일 목록
     * @return 저장된 파일 경로 목록
     */
    public List<String> saveImages(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> savedPaths = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                savedPaths.add(saveImage(file));
            }
        }
        return savedPaths;
    }

    /**
     * 전문가 증빙 이미지 파일을 저장합니다.
     *
     * @param files 업로드할 이미지 파일 목록
     * @return 저장된 파일 경로 목록
     */
    public List<String> saveExpertDocuments(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> savedPaths = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                savedPaths.add(saveImage(file, expertDocumentUploadPath));
            }
        }
        return savedPaths;
    }

    /**
     * 여러 동영상 파일을 저장합니다.
     *
     * @param files 업로드할 동영상 파일 목록
     * @return 저장된 파일 경로 목록
     */
    public List<String> saveVideos(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> savedPaths = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                savedPaths.add(saveVideo(file));
            }
        }
        return savedPaths;
    }

    /**
     * 파일을 저장합니다.
     *
     * @param file 업로드할 파일
     * @param basePath 저장할 기본 경로
     * @return 저장된 파일의 상대 경로
     */
    private String saveFile(MultipartFile file, String basePath) {
        try {
            // 날짜별 디렉토리 생성 (2024/01/)
            LocalDate now = LocalDate.now();
            String dateDir = now.format(DateTimeFormatter.ofPattern("yyyy/MM"));
            Path datePath = Paths.get(basePath, dateDir);

            // 디렉토리가 없으면 생성
            if (!Files.exists(datePath)) {
                Files.createDirectories(datePath);
            }

            // 고유한 파일명 생성 (UUID + 원본파일명)
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID().toString() + "_" +
                    sanitizeFilename(originalFilename) + "." + extension;

            // 파일 저장
            Path filePath = datePath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath);

            // 상대 경로 반환 (예: 2024/01/uuid_filename.jpg)
            return dateDir + "/" + uniqueFilename;

        } catch (IOException e) {
            log.error("파일 저장 실패: {}", e.getMessage(), e);
            throw new BusinessLogicException(ExceptionCode.FILE_SAVE_FAILED);
        }
    }

    /**
     * 파일을 검증합니다.
     *
     * @param file 검증할 파일
     * @param allowedExtensions 허용된 확장자 목록
     * @param fileType 파일 타입 (이미지/동영상)
     */
    private void validateFile(MultipartFile file, List<String> allowedExtensions, String fileType) {
        if (file == null || file.isEmpty()) {
            throw new BusinessLogicException(ExceptionCode.FILE_EMPTY);
        }

        // 파일 크기 검증
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessLogicException(ExceptionCode.FILE_SIZE_EXCEEDED);
        }

        // 확장자 검증
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new BusinessLogicException(ExceptionCode.FILE_NAME_INVALID);
        }

        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!allowedExtensions.contains(extension)) {
            throw new BusinessLogicException(ExceptionCode.FILE_EXTENSION_INVALID);
        }

        // MIME 타입 검증 (선택사항)
        String contentType = file.getContentType();
        if (contentType == null || !isValidContentType(contentType, fileType)) {
            log.warn("의심스러운 MIME 타입: {}", contentType);
        }
    }

    /**
     * 파일 확장자를 추출합니다.
     */
    private String getFileExtension(String filename) {
        if (filename == null) return "png"; //

        int lastDotIndex = filename.lastIndexOf('.');

        // 마침표가 없거나(-1), 파일명의 마지막이 마침표인 경우를 체크합니다.
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "png"; // 기본 확장자를 반환하여 에러를 방지합니다.
        }
        return filename.substring(lastDotIndex + 1);
    }

    /**
     * 파일명에서 위험한 문자를 제거합니다.
     */
    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isEmpty()) return "unknown"; //

        // 확장자가 포함된 전체 파일명이 들어올 경우를 대비해 마침표 위치를 찾습니다.
        int lastDotIndex = filename.lastIndexOf('.');
        String nameWithoutExt;

        if (lastDotIndex != -1) {
            // 마침표가 있는 경우 그 앞부분만 추출합니다.
            nameWithoutExt = filename.substring(0, lastDotIndex);
        } else {
            // 마침표가 없는 경우 전체를 파일명으로 사용합니다.
            nameWithoutExt = filename;
        }

        // 위험한 문자 제거 (경로 조작 방지)
        return nameWithoutExt.replaceAll("[^a-zA-Z0-9가-힣._-]", "_");
    }

    /**
     * MIME 타입이 유효한지 확인합니다.
     */
    private boolean isValidContentType(String contentType, String fileType) {
        if (fileType.equals("이미지")) {
            return contentType != null && contentType.startsWith("image/");
        } else if (fileType.equals("동영상")) {
            return contentType != null && contentType.startsWith("video/");
        }
        return false;
    }

    /**
     * 파일을 삭제합니다.
     *
     * @param filePath 삭제할 파일의 상대 경로
     */
    public void deleteFile(String filePath, String basePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        try {
            Path fullPath = Paths.get(basePath, filePath);
            if (Files.exists(fullPath)) {
                Files.delete(fullPath);
                log.info("파일 삭제 완료: {}", fullPath);
            }
        } catch (IOException e) {
            log.error("파일 삭제 실패: {}", e.getMessage(), e);
        }
    }

    /**
     * 프로필 이미지를 삭제합니다.
     * @param filename 삭제할 파일명 (예: user123.jpg)
     */
    public void deleteProfileImage(String filename) {
        // profileUploadPath 경로에서 파일을 찾아서 삭제합니다.
        deleteFile(filename, profileUploadPath);
    }

    /**
     * 이미지 파일을 삭제합니다.
     */
    public void deleteImage(String filePath) {
        deleteFile(filePath, imageUploadPath);
    }

    /**
     * 동영상 파일을 삭제합니다.
     */
    public void deleteVideo(String filePath) {
        deleteFile(filePath, videoUploadPath);
    }

    /**
     * 여러 이미지 파일을 삭제합니다.
     */
    public void deleteImages(List<String> filePaths) {
        if (filePaths == null) return;
        filePaths.forEach(this::deleteImage);
    }

    /**
     * 전문가 증빙 이미지를 삭제합니다.
     */
    public void deleteExpertDocuments(List<String> filePaths) {
        if (filePaths == null) return;
        filePaths.forEach(path -> deleteFile(path, expertDocumentUploadPath));
    }

    /**
     * 여러 동영상 파일을 삭제합니다.
     */
    public void deleteVideos(List<String> filePaths) {
        if (filePaths == null) return;
        filePaths.forEach(this::deleteVideo);
    }

    /**
     * 상대 경로를 전체 URL로 변환합니다.
     * 클라이언트가 파일에 접근할 수 있는 HTTP URL을 생성합니다.
     *
     * @param relativePath 상대 경로 (예: 2024/01/uuid_filename.jpg)
     * @param isImage 이미지인지 동영상인지 여부
     * @return 전체 URL (예: http://localhost:8090/api/v1/files/images/2024/01/uuid_filename.jpg)
     */
    public String getFileUrl(String relativePath, boolean isImage) {
        return buildFileUrl(relativePath, isImage ? "images" : "videos");
    }

    /**
     * 여러 이미지 경로를 URL 목록으로 변환합니다.
     *
     * @param imagePaths 이미지 파일의 상대 경로 목록
     * @return 이미지 파일 URL 목록
     */
    public List<String> getImageUrls(List<String> imagePaths) {
        if (imagePaths == null || imagePaths.isEmpty()) {
            return new ArrayList<>();
        }
        return imagePaths.stream()
                .map(path -> getFileUrl(path, true))
                .filter(url -> url != null)
                .toList();
    }

    /**
     * 여러 동영상 경로를 URL 목록으로 변환합니다.
     *
     * @param videoPaths 동영상 파일의 상대 경로 목록
     * @return 동영상 파일 URL 목록
     */
    public List<String> getVideoUrls(List<String> videoPaths) {
        if (videoPaths == null || videoPaths.isEmpty()) {
            return new ArrayList<>();
        }
        return videoPaths.stream()
                .map(path -> getFileUrl(path, false))
                .filter(url -> url != null)
                .toList();
    }

    /**
     * 전문가 증빙 이미지 경로를 URL 목록으로 변환합니다.
     */
    public List<String> getExpertDocumentUrls(List<String> documentPaths) {
        if (documentPaths == null || documentPaths.isEmpty()) {
            return new ArrayList<>();
        }
        return documentPaths.stream()
                .map(path -> buildFileUrl(path, "expert-documents"))
                .filter(url -> url != null)
                .toList();
    }

    /**
     * 프로필 이미지 경로를 전체 URL로 변환합니다.
     * account_id를 파일명으로 사용하는 프로필 이미지의 URL을 생성합니다.
     *
     * @param filename 파일명 (예: user123.jpg)
     * @return 전체 URL (예: http://localhost:8090/api/v1/files/user/profile/user123.jpg)
     */
    public String getProfileImageUrl(String filename) {
        if (filename == null || filename.isEmpty()) {
            return null;
        }
        return String.format("http://%s:%s/api/v1/files/user/profile/%s",
                serverAddress, serverPort, filename);
    }

    private String buildFileUrl(String relativePath, String typeSegment) {
        if (relativePath == null || relativePath.isEmpty()) {
            return null;
        }

        String[] parts = relativePath.split("/");
        if (parts.length < 3) {
            log.warn("잘못된 경로 형식: {}", relativePath);
            return null;
        }

        String year = parts[0];
        String month = parts[1];
        String filename = parts[2];

        return String.format("http://%s:%s/api/v1/files/%s/%s/%s/%s",
                serverAddress, serverPort, typeSegment, year, month, filename);
    }

    /**
     * 마이콧 프렌즈 매장 이미지 및 메뉴 이미지를 저장합니다.
     * 파일명 형식: 매장명_메뉴명.확장자 (예: 마이콧식당_비빔밥.jpg)
     *
     * @param file 업로드할 이미지 파일
     * @param storeName 매장명
     * @param itemName 메뉴명 또는 "대표이미지"
     * @return 저장된 파일의 상대 경로 (YYYY/MM/파일명)
     */
    public String saveFriendsImage(MultipartFile file, String storeName, String itemName) {
        validateFile(file, ALLOWED_IMAGE_EXTENSIONS, "이미지");

        try {
            // 1. 저장 디렉토리 생성 (YYYY/MM)
            LocalDate now = LocalDate.now();
            String dateDir = now.format(DateTimeFormatter.ofPattern("yyyy/MM"));
            Path datePath = Paths.get(imageUploadPath, dateDir);

            if (!Files.exists(datePath)) {
                Files.createDirectories(datePath);
            }

            // 2. 파일명 생성: 매장명_메뉴명.확장자 (위험문자 제거 및 중복 방지용 UUID 살짝 추가 권장)
            String extension = getFileExtension(file.getOriginalFilename());

            // 매장명과 메뉴명에서 특수문자 제거
            String sanitizedStore = sanitizeFilename(storeName);
            String sanitizedItem = sanitizeFilename(itemName);

            // 완전 중복을 피하기 위해 뒤에 4자리 UUID를 붙이는 것이 안전합니다.
            String shortUuid = UUID.randomUUID().toString().substring(0, 4);
            String filename = UUID.randomUUID().toString() + "." + extension;
            // 3. 파일 저장
            Path filePath = datePath.resolve(filename);
            Files.copy(file.getInputStream(), filePath);

            return dateDir + "/" + filename;

        } catch (IOException e) {
            log.error("프렌즈 이미지 저장 실패: {}", e.getMessage(), e);
            throw new BusinessLogicException(ExceptionCode.FILE_SAVE_FAILED);
        }
    }

    /**
     * 매장의 상세 이미지들을 일괄 저장합니다.
     * * @param files 업로드할 이미지 파일 리스트
     * @param storeName 매장명 (파일명 생성용)
     * @return 저장된 파일들의 상대 경로 리스트
     */
    public List<String> saveFriendsImages(List<MultipartFile> files, String storeName) {
        if (files == null || files.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> savedPaths = new ArrayList<>();
        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);
            if (!file.isEmpty()) {
                // 상세 이미지임을 표시하기 위해 "상세_" + 순번을 넘김
                String path = saveFriendsImage(file, storeName, "상세_" + (i + 1));
                savedPaths.add(path);
            }
        }
        return savedPaths;
    }

    /**
     * 매장 및 메뉴 이미지의 전체 URL을 생성합니다.
     * @param path DB에 저장된 상대 경로 (예: 2026/01/마이콧_메뉴_abcd.jpg)
     */
    public String getFriendsImageUrl(String path) {
        // "images" 세그먼트를 사용하여 URL을 빌드합니다.
        return buildFileUrl(path, "images");
    }
}