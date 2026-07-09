package com.delta.player.service;

import com.delta.common.exception.BusinessException;
import com.delta.common.security.LoginUser;
import com.delta.player.dto.SavePlayerPhotoRequest;
import com.delta.player.dto.SavePlayerVoiceRequest;
import com.delta.player.dto.SaveReviewRequest;
import com.delta.player.entity.PlayerPhoto;
import com.delta.player.entity.PlayerVoice;
import com.delta.player.entity.Review;
import com.delta.player.repository.PlayerPhotoRepository;
import com.delta.player.repository.PlayerVoiceRepository;
import com.delta.player.repository.ReviewRepository;
import com.delta.report.entity.ServiceRecord;
import com.delta.report.enums.ServiceRecordStatus;
import com.delta.report.repository.ServiceRecordRepository;
import com.delta.system.enums.UserRole;
import com.delta.system.entity.UserAccount;
import com.delta.system.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlayerContentService {

    private final PlayerVoiceRepository playerVoiceRepository;
    private final PlayerPhotoRepository playerPhotoRepository;
    private final ReviewRepository reviewRepository;
    private final UserAccountRepository userAccountRepository;
    private final ServiceRecordRepository serviceRecordRepository;

    public PlayerContentService(PlayerVoiceRepository playerVoiceRepository,
                                PlayerPhotoRepository playerPhotoRepository,
                                ReviewRepository reviewRepository,
                                UserAccountRepository userAccountRepository,
                                ServiceRecordRepository serviceRecordRepository) {
        this.playerVoiceRepository = playerVoiceRepository;
        this.playerPhotoRepository = playerPhotoRepository;
        this.reviewRepository = reviewRepository;
        this.userAccountRepository = userAccountRepository;
        this.serviceRecordRepository = serviceRecordRepository;
    }

    public List<PlayerVoice> listMyVoices(Long playerId) {
        return playerVoiceRepository.findByPlayerIdOrderBySortOrderAsc(playerId);
    }

    public List<PlayerPhoto> listMyPhotos(Long playerId) {
        return playerPhotoRepository.findByPlayerIdOrderBySortOrderAsc(playerId);
    }

    public List<Review> listMyReviews(Long playerId) {
        return reviewRepository.findByPlayerIdOrderByCreatedAtDesc(playerId);
    }

    @Transactional
    public PlayerVoice saveVoice(LoginUser loginUser, SavePlayerVoiceRequest request) {
        assertPlayer(loginUser);
        PlayerVoice voice = new PlayerVoice();
        voice.setPlayerId(loginUser.userId());
        voice.setTitle(request.title());
        voice.setType(request.type());
        voice.setUrl(request.url());
        voice.setDuration(request.duration() != null && request.duration() >= 1 ? request.duration() : 1);
        voice.setSortOrder(request.sortOrder());
        voice.setCreatedAt(LocalDateTime.now());
        return playerVoiceRepository.save(voice);
    }

    @Transactional
    public PlayerPhoto savePhoto(LoginUser loginUser, SavePlayerPhotoRequest request) {
        assertPlayer(loginUser);
        PlayerPhoto photo = new PlayerPhoto();
        photo.setPlayerId(loginUser.userId());
        photo.setUrl(request.url());
        photo.setCategory(request.category());
        photo.setSortOrder(request.sortOrder());
        photo.setCreatedAt(LocalDateTime.now());
        return playerPhotoRepository.save(photo);
    }

    @Transactional
    public Review saveReview(LoginUser loginUser, SaveReviewRequest request) {
        if (UserRole.valueOf(loginUser.role()) != UserRole.BOSS) {
            throw new BusinessException("仅老板可以评价");
        }
        reviewRepository.findByServiceRecordIdAndBossId(request.serviceRecordId(), loginUser.userId()).ifPresent(r -> {
            throw new BusinessException("该订单已评价");
        });
        ServiceRecord record = serviceRecordRepository.findById(request.serviceRecordId())
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!record.getBossId().equals(loginUser.userId())) {
            throw new BusinessException("只能评价自己的订单");
        }
        if (!record.getPlayerId().equals(request.playerId())) {
            throw new BusinessException("评价陪玩与订单不一致");
        }
        if (record.getStatus() != ServiceRecordStatus.APPROVED) {
            throw new BusinessException("订单未完成，不能评价");
        }
        UserAccount player = userAccountRepository.findById(request.playerId())
                .orElseThrow(() -> new BusinessException("陪玩师不存在"));
        if (player.getRole() != UserRole.PLAYER) {
            throw new BusinessException("只能评价陪玩师");
        }

        Review review = new Review();
        review.setServiceRecordId(request.serviceRecordId());
        review.setBossId(loginUser.userId());
        review.setPlayerId(request.playerId());
        review.setRating(request.rating());
        review.setContent(request.content());
        review.setTags(request.tags());
        review.setCreatedAt(LocalDateTime.now());
        Review saved = reviewRepository.save(review);

        int oldCount = player.getRatingCount() == null ? 0 : player.getRatingCount();
        BigDecimal oldRating = player.getRating() == null ? BigDecimal.ZERO : player.getRating();
        BigDecimal total = oldRating.multiply(BigDecimal.valueOf(oldCount)).add(BigDecimal.valueOf(request.rating()));
        int newCount = oldCount + 1;
        player.setRating(total.divide(BigDecimal.valueOf(newCount), 2, RoundingMode.HALF_UP));
        player.setRatingCount(newCount);
        userAccountRepository.save(player);
        return saved;
    }

    private void assertPlayer(LoginUser loginUser) {
        if (UserRole.valueOf(loginUser.role()) != UserRole.PLAYER) {
            throw new BusinessException("仅陪玩师可操作展示资料");
        }
    }
}
