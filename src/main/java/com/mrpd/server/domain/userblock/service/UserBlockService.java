package com.mrpd.server.domain.userblock.service;

import com.mrpd.server.domain.user.entity.User;
import com.mrpd.server.domain.user.repository.UserRepository;
import com.mrpd.server.domain.userblock.entity.UserBlock;
import com.mrpd.server.domain.userblock.repository.UserBlockRepository;
import com.mrpd.server.global.exeption.BusinessLogicException;
import com.mrpd.server.global.exeption.ExceptionCode;
import com.mrpd.server.global.rsdata.RsData;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserBlockService {

    private final UserBlockRepository userBlockRepository;
    private final UserRepository userRepository;

    @Transactional
    public RsData<String> blockUser(Long blockerId, Long blockedId) {
        if (blockerId.equals(blockedId)) {
            throw new RuntimeException("자기 자신을 차단할 수 없습니다.");
        }

        if (userBlockRepository.existsByBlockerIdAndBlockedId(blockerId, blockedId)) {
            throw new RuntimeException("이미 차단한 사용자입니다.");
        }

        User blocker =
                userRepository
                        .findById(blockerId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));
        User blocked =
                userRepository
                        .findById(blockedId)
                        .orElseThrow(
                                () -> new BusinessLogicException(ExceptionCode.USER_NOT_FOUND));

        UserBlock userBlock = UserBlock.builder().blocker(blocker).blocked(blocked).build();
        userBlockRepository.save(userBlock);

        return new RsData<>("201", "사용자를 차단했습니다.", "Success");
    }

    @Transactional
    public RsData<String> unblockUser(Long blockerId, Long blockedId) {
        UserBlock userBlock =
                userBlockRepository
                        .findByBlockerIdAndBlockedId(blockerId, blockedId)
                        .orElseThrow(() -> new RuntimeException("차단 내역을 찾을 수 없습니다."));

        userBlockRepository.delete(userBlock);

        return new RsData<>("200", "차단이 해제되었습니다.", "Success");
    }

    @Transactional(readOnly = true)
    public List<Long> getBlockedUserIds(Long blockerId) {
        if (blockerId == null) return List.of();
        return userBlockRepository.findBlockedUserIdsByBlockerId(blockerId);
    }

    @Transactional(readOnly = true)
    public RsData<List<com.mrpd.server.domain.userblock.dto.response.UserBlockResponse>>
            getBlockedUsersList(Long blockerId) {
        List<UserBlock> blocks =
                userBlockRepository.findAllByBlockerIdOrderByCreatedAtDesc(blockerId);

        List<com.mrpd.server.domain.userblock.dto.response.UserBlockResponse> response =
                blocks.stream()
                        .map(
                                block ->
                                        com.mrpd.server.domain.userblock.dto.response
                                                .UserBlockResponse.builder()
                                                .id(block.getId())
                                                .blockedUserId(block.getBlocked().getId())
                                                .nickname(block.getBlocked().getNickname())
                                                .profileUrl(
                                                        block.getBlocked()
                                                                .getProfile()) // Note: The profile
                                                // URL could be
                                                // mapped properly
                                                // using S3 service
                                                // if needed, but
                                                // relative URL is
                                                // fine for now
                                                .build())
                        .collect(Collectors.toList());

        return new RsData<>("200", "조회 성공", response);
    }
}
