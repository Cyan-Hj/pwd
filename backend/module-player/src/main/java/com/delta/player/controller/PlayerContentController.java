package com.delta.player.controller;

import com.delta.common.api.ApiResponse;
import com.delta.common.security.LoginUser;
import com.delta.player.dto.SavePlayerPhotoRequest;
import com.delta.player.dto.SavePlayerVoiceRequest;
import com.delta.player.dto.SaveReviewRequest;
import com.delta.player.service.PlayerContentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/player-content")
public class PlayerContentController {

    private final PlayerContentService playerContentService;

    public PlayerContentController(PlayerContentService playerContentService) {
        this.playerContentService = playerContentService;
    }

    @GetMapping("/voices/me")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> myVoices(Authentication authentication) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(playerContentService.listMyVoices(loginUser.userId()));
    }

    @PostMapping("/voices/me")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> saveVoice(Authentication authentication, @Valid @RequestBody SavePlayerVoiceRequest request) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(playerContentService.saveVoice(loginUser, request));
    }

    @GetMapping("/photos/me")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> myPhotos(Authentication authentication) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(playerContentService.listMyPhotos(loginUser.userId()));
    }

    @PostMapping("/photos/me")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> savePhoto(Authentication authentication, @Valid @RequestBody SavePlayerPhotoRequest request) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(playerContentService.savePhoto(loginUser, request));
    }

    @GetMapping("/reviews/me")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> myReviews(Authentication authentication) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(playerContentService.listMyReviews(loginUser.userId()));
    }

    @PostMapping("/reviews")
    @PreAuthorize("hasRole('BOSS')")
    public ApiResponse<?> saveReview(Authentication authentication, @Valid @RequestBody SaveReviewRequest request) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(playerContentService.saveReview(loginUser, request));
    }
}
