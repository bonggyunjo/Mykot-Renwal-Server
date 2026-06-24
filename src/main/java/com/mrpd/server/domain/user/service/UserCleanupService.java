package com.mrpd.server.domain.user.service;

import com.mrpd.server.domain.bookmark.repository.BookMarkRepository;
import com.mrpd.server.domain.image.service.FileStorageService;
import com.mrpd.server.domain.localroute.entity.Route;
import com.mrpd.server.domain.localroute.repository.RouteItemLikeRepository;
import com.mrpd.server.domain.localroute.repository.RouteLikeRepository;
import com.mrpd.server.domain.localroute.repository.RouteRepository;
import com.mrpd.server.domain.post.entity.Post;
import com.mrpd.server.domain.post.repository.PostRepository;
import com.mrpd.server.domain.postlike.repository.PostLikeRepository;
import com.mrpd.server.domain.search.repository.IntegratedSearchRepository;
import com.mrpd.server.domain.supporter.repository.SupporterRepository;
import com.mrpd.server.domain.user.entity.Role;
import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserCleanupService {

    private final UserRepository userRepository;
    private final SupporterRepository supporterRepository;
    private final IntegratedSearchRepository integratedSearchRepository;
    private final FileStorageService fileStorageService;
    private final PostRepository postRepository;
    private final RouteRepository routeRepository;
    private final BookMarkRepository bookMarkRepository;
    private final RouteLikeRepository routeLikeRepository;
    private final PostLikeRepository postLikeRepository;
    private final RouteItemLikeRepository routeItemLikeRepository;

    @Transactional
    public void cleanupUserData(Long userId) {
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        supporterRepository
                .findByUserIdWithAttachments(userId)
                .ifPresent(
                        supporter -> {
                            if (supporter.getProfileImageUrl() != null) {
                                fileStorageService.deleteProfileImage(
                                        supporter.getProfileImageUrl());
                            }
                            if (supporter.getAttachments() != null) {
                                supporter
                                        .getAttachments()
                                        .forEach(
                                                attachment ->
                                                        fileStorageService.deleteExpertDocument(
                                                                attachment.getFileUrl()));
                            }
                            List<Post> privateMatePosts =
                                    postRepository.findAllByMateIdAndIsSharedFalse(
                                            supporter.getId());
                            deletePostsWithFiles(privateMatePosts);

                            bookMarkRepository.deleteBySupporterId(supporter.getId());
                            integratedSearchRepository.deleteByDomainTypeAndDomainId(
                                    "SUPPORTER", supporter.getId());
                            supporterRepository.delete(supporter);
                        });

        if (user.getRoles().contains(Role.SUPPORTER)) {
            user.getRoles().remove(Role.SUPPORTER);
        }

        List<String> allRouteImagePaths = routeRepository.findImagePathsByUserId(userId);
        if (allRouteImagePaths != null && !allRouteImagePaths.isEmpty()) {
            for (String path : allRouteImagePaths) {
                try {
                    fileStorageService.deleteImage(path);
                } catch (Exception e) {
                    log.error("루트 이미지 파일 삭제 중 오류 발생: path={}, message={}", path, e.getMessage());
                }
            }
        }

        List<Route> userRoutes = routeRepository.findAllByUserIdWithRouteItems(userId);
        for (Route route : userRoutes) {
            List<Post> privateRoutePosts =
                    postRepository.findAllByRouteIdAndIsSharedFalse(route.getId());
            deletePostsWithFiles(privateRoutePosts);

            integratedSearchRepository.deleteByDomainTypeAndDomainId("ROUTE", route.getId());
            bookMarkRepository.deleteByRouteId(route.getId());
            routeLikeRepository.deleteByRouteId(route.getId());
            postRepository.anonymizeRouteReviews(route.getId());
            routeRepository.delete(route);
        }

        bookMarkRepository.deleteByUserId(userId);
        routeLikeRepository.anonymizeUserLikes(userId);
        postLikeRepository.anonymizeUserLikes(userId);
        routeItemLikeRepository.anonymizeUserLikes(userId);
    }

    private void deletePostsWithFiles(List<Post> posts) {
        if (posts == null || posts.isEmpty()) return;

        for (Post post : posts) {
            if (post.getImagePaths() != null && !post.getImagePaths().isEmpty()) {
                fileStorageService.deleteImages(post.getImagePaths());
            }
            if (post.getVideoPaths() != null && !post.getVideoPaths().isEmpty()) {
                fileStorageService.deleteVideos(post.getVideoPaths());
            }
        }

        for (Post post : posts) {
            integratedSearchRepository.deleteByDomainTypeAndDomainId("POST", post.getId());
            postRepository.delete(post);
        }
    }
}
