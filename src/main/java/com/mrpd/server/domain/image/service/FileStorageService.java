package com.mrpd.server.domain.image.service;

import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

    @Value("${custom.site.backUrl:}")
    private String baseUrl;

    @Value("${file.upload.popup.image}")
    private String popupUploadPath;

    private static final int MAX_WIDTH = 1280;
    private static final float COMPRESSION_QUALITY = 0.75f;
    private static final String TARGET_IMAGE_EXT = "jpg";

    private static final List<String> ALLOWED_IMAGE_EXTENSIONS =
            List.of("jpg", "jpeg", "png", "gif", "webp", "bmp");
    private static final List<String> ALLOWED_VIDEO_EXTENSIONS =
            List.of("mp4", "avi", "mov", "wmv", "flv", "webm", "mkv");
    private static final List<String> ALLOWED_DOCUMENT_EXTENSIONS =
            List.of("jpg", "jpeg", "png", "pdf");
    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024;

    public String saveImage(MultipartFile file) {
        return saveProcessedImage(file, imageUploadPath);
    }

    public String saveVideo(MultipartFile file) {
        return saveFile(file, videoUploadPath, ALLOWED_VIDEO_EXTENSIONS, "동영상");
    }

    public String saveExpertDocument(MultipartFile file) {
        return saveFile(file, expertDocumentUploadPath, ALLOWED_DOCUMENT_EXTENSIONS, "증빙서류");
    }

    public String saveProfileImage(MultipartFile file) {
        return saveProcessedImage(file, profileUploadPath);
    }

    public List<String> saveImages(List<MultipartFile> files) {
        return files == null
                ? new ArrayList<>()
                : files.stream().filter(f -> !f.isEmpty()).map(this::saveImage).toList();
    }

    public List<String> saveVideos(List<MultipartFile> files) {
        return files == null
                ? new ArrayList<>()
                : files.stream().filter(f -> !f.isEmpty()).map(this::saveVideo).toList();
    }

    public List<String> saveExpertDocuments(List<MultipartFile> files) {
        return files == null
                ? new ArrayList<>()
                : files.stream()
                        .filter(f -> !f.isEmpty())
                        .map(this::saveExpertDocument) // 새로 만든 메서드 호출
                        .toList();
    }

    public String saveProfileImageByAccountId(MultipartFile file, String accountId) {
        validateFile(file, ALLOWED_IMAGE_EXTENSIONS, "이미지");
        try {
            Path directory = Paths.get(profileUploadPath);
            if (!Files.exists(directory)) Files.createDirectories(directory);

            String filename = sanitizeAccountId(accountId) + "." + TARGET_IMAGE_EXT;
            File destination = directory.resolve(filename).toFile();

            Thumbnails.of(file.getInputStream())
                    .size(600, 600)
                    .outputFormat(TARGET_IMAGE_EXT)
                    .outputQuality(COMPRESSION_QUALITY)
                    .toFile(destination);

            return filename;
        } catch (IOException e) {
            throw new BusinessLogicException(ExceptionCode.FILE_SAVE_FAILED);
        }
    }

    public String saveFriendsImage(MultipartFile file, String storeName, String itemName) {
        return saveImage(file);
    }

    public List<String> saveFriendsImages(List<MultipartFile> files, String storeName) {
        return saveImages(files);
    }

    public String getFileUrl(String relativePath, boolean isImage) {
        return buildFileUrl(relativePath, isImage ? "images" : "videos");
    }

    public List<String> getImageUrls(List<String> imagePaths) {
        return imagePaths == null
                ? new ArrayList<>()
                : imagePaths.stream()
                        .map(p -> getFileUrl(p, true))
                        .filter(Objects::nonNull)
                        .toList();
    }

    public List<String> getVideoUrls(List<String> videoPaths) {
        return videoPaths == null
                ? new ArrayList<>()
                : videoPaths.stream()
                        .map(p -> getFileUrl(p, false))
                        .filter(Objects::nonNull)
                        .toList();
    }

    public String getProfileImageUrl(String filename) {
        if (filename == null || filename.isEmpty()) return null;
        return String.format("%s/api/v1/files/user/profile/%s", baseUrl, filename);
    }

    public List<String> getExpertDocumentUrls(List<String> documentPaths) {
        return documentPaths == null
                ? new ArrayList<>()
                : documentPaths.stream()
                        .map(p -> buildFileUrl(p, "expert-documents"))
                        .filter(Objects::nonNull)
                        .toList();
    }

    public String getFriendsImageUrl(String path) {
        if (path != null && (path.startsWith("http://") || path.startsWith("https://"))) {
            return path;
        }
        return buildFileUrl(path, "images");
    }

    private String buildFileUrl(String relativePath, String typeSegment) {
        if (relativePath == null || relativePath.isEmpty()) return null;
        return String.format("%s/api/v1/files/%s/%s", baseUrl, typeSegment, relativePath);
    }

    public void deleteImage(String path) {
        deleteFile(path, imageUploadPath);
    }

    public void deleteVideo(String path) {
        deleteFile(path, videoUploadPath);
    }

    public void deleteProfileImage(String name) {
        deleteFile(name, profileUploadPath);
    }

    public void deleteExpertDocument(String path) {
        deleteFile(path, expertDocumentUploadPath);
    }

    public void deleteImages(List<String> paths) {
        if (paths != null) paths.forEach(this::deleteImage);
    }

    public void deleteVideos(List<String> paths) {
        if (paths != null) paths.forEach(this::deleteVideo);
    }

    public void deleteExpertDocuments(List<String> paths) {
        if (paths != null) paths.forEach(p -> deleteFile(p, expertDocumentUploadPath));
    }

    private String saveProcessedImage(MultipartFile file, String basePath) {
        validateFile(file, ALLOWED_IMAGE_EXTENSIONS, "이미지");
        try {
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
            Path targetDir = Paths.get(basePath, dateDir);
            if (!Files.exists(targetDir)) Files.createDirectories(targetDir);

            String uniqueName =
                    UUID.randomUUID()
                            + "_"
                            + sanitizeFilename(file.getOriginalFilename())
                            + "."
                            + TARGET_IMAGE_EXT;
            File destination = targetDir.resolve(uniqueName).toFile();

            Thumbnails.of(file.getInputStream())
                    .size(MAX_WIDTH, MAX_WIDTH)
                    .outputFormat(TARGET_IMAGE_EXT)
                    .outputQuality(COMPRESSION_QUALITY)
                    .toFile(destination);

            return dateDir + "/" + uniqueName;
        } catch (IOException e) {
            log.error("이미지 압축 처리 실패", e);
            throw new BusinessLogicException(ExceptionCode.FILE_SAVE_FAILED);
        }
    }

    private String saveFile(
            MultipartFile file, String basePath, List<String> allowed, String type) {
        validateFile(file, allowed, type);
        try {
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
            Path targetPath = Paths.get(basePath, dateDir);
            if (!Files.exists(targetPath)) Files.createDirectories(targetPath);
            String uniqueName =
                    UUID.randomUUID()
                            + "_"
                            + sanitizeFilename(file.getOriginalFilename())
                            + "."
                            + getFileExtension(file.getOriginalFilename());
            Files.copy(file.getInputStream(), targetPath.resolve(uniqueName));
            return dateDir + "/" + uniqueName;
        } catch (IOException e) {
            throw new BusinessLogicException(ExceptionCode.FILE_SAVE_FAILED);
        }
    }

    private void validateFile(MultipartFile file, List<String> allowed, String type) {
        if (file == null || file.isEmpty())
            throw new BusinessLogicException(ExceptionCode.FILE_EMPTY);
        if (file.getSize() > MAX_FILE_SIZE)
            throw new BusinessLogicException(ExceptionCode.FILE_SIZE_EXCEEDED);
        String ext = getFileExtension(file.getOriginalFilename()).toLowerCase();
        if (!allowed.contains(ext))
            throw new BusinessLogicException(ExceptionCode.FILE_EXTENSION_INVALID);
    }

    private String getFileExtension(String fn) {
        return (fn == null || !fn.contains(".")) ? "" : fn.substring(fn.lastIndexOf(".") + 1);
    }

    private String sanitizeFilename(String fn) {
        if (fn == null) return "unknown";
        String name = fn.contains(".") ? fn.substring(0, fn.lastIndexOf(".")) : fn;
        return name.replaceAll("[^a-zA-Z0-9가-힣._-]", "_");
    }

    private String sanitizeAccountId(String id) {
        if (id == null || id.isEmpty())
            throw new BusinessLogicException(ExceptionCode.FILE_NAME_INVALID);
        return id.replaceAll("[^a-zA-Z0-9가-힣._-]", "_");
    }

    private void deleteFile(String path, String base) {
        try {
            if (path != null) Files.deleteIfExists(Paths.get(base, path));
        } catch (IOException e) {
            log.error("삭제 실패: {}", path);
        }
    }

    public String saveRouteCover(MultipartFile file) {
        return saveProcessedImage(file, imageUploadPath);
    }

    public String saveRouteItemImage(MultipartFile file) {
        return saveProcessedImage(file, imageUploadPath);
    }

    public String getRouteImageUrl(String path) {
        if (path == null || path.isEmpty()) return null;
        if (path.startsWith("http")) return path;
        return buildFileUrl(path, "images");
    }

    public List<String> getRouteItemImageUrls(List<String> paths) {
        return paths == null
                ? new ArrayList<>()
                : paths.stream().map(this::getRouteImageUrl).filter(Objects::nonNull).toList();
    }

    public String savePopupImage(MultipartFile file) {
        return saveProcessedImage(file, popupUploadPath);
    }

    public String getPopupImageUrl(String path) {
        if (path == null || path.isEmpty()) return null;
        return buildFileUrl(path, "images");
    }

    public void deletePopupImage(String path) {
        deleteFile(path, popupUploadPath);
    }
}
