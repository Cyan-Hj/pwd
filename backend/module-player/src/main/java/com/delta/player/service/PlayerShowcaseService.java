package com.delta.player.service;

import com.delta.player.dto.PlayerCardResponse;
import com.delta.player.dto.PlayerProfileResponse;
import com.delta.player.repository.PlayerPhotoRepository;
import com.delta.player.repository.PlayerVoiceRepository;
import com.delta.player.repository.ReviewRepository;
import com.delta.system.entity.UserAccount;
import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import com.delta.system.repository.UserAccountRepository;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PlayerShowcaseService {

    private final UserAccountRepository userAccountRepository;
    private final PlayerVoiceRepository playerVoiceRepository;
    private final PlayerPhotoRepository playerPhotoRepository;
    private final ReviewRepository reviewRepository;

    public PlayerShowcaseService(UserAccountRepository userAccountRepository,
                                 PlayerVoiceRepository playerVoiceRepository,
                                 PlayerPhotoRepository playerPhotoRepository,
                                 ReviewRepository reviewRepository) {
        this.userAccountRepository = userAccountRepository;
        this.playerVoiceRepository = playerVoiceRepository;
        this.playerPhotoRepository = playerPhotoRepository;
        this.reviewRepository = reviewRepository;
    }

    public List<PlayerCardResponse> listPlayers() {
        return userAccountRepository.findByRoleAndStatus(UserRole.PLAYER, UserStatus.ACTIVE).stream()
                .map(this::toCard)
                .toList();
    }

    public PlayerProfileResponse getProfile(Long playerId) {
        UserAccount user = userAccountRepository.findById(playerId).orElseThrow();
        return new PlayerProfileResponse(
                user.getId(),
                user.getNickname(),
                user.getAvatar(),
                user.getPlayerNo(),
                user.getLevelName(),
                user.getPricePerHour(),
                user.getTotalOrders(),
                user.getRating(),
                user.getOnlineStatus(),
                user.getServiceRegion(),
                user.getBio(),
                user.getAvailableHours(),
                splitTags(user.getServiceTags()),
                playerVoiceRepository.findByPlayerIdOrderBySortOrderAsc(playerId),
                playerPhotoRepository.findByPlayerIdOrderBySortOrderAsc(playerId),
                reviewRepository.findByPlayerIdOrderByCreatedAtDesc(playerId)
        );
    }

    private PlayerCardResponse toCard(UserAccount user) {
        return new PlayerCardResponse(
                user.getId(),
                user.getNickname(),
                user.getAvatar(),
                user.getLevelName(),
                user.getPricePerHour(),
                user.getRating(),
                user.getTotalOrders(),
                user.getBio(),
                user.getOnlineStatus(),
                splitTags(user.getServiceTags())
        );
    }

    private List<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isBlank())
                .toList();
    }
}
