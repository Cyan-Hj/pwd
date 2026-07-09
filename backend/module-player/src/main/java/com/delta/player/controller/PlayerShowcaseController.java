package com.delta.player.controller;

import com.delta.common.api.ApiResponse;
import com.delta.player.service.PlayerShowcaseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players")
public class PlayerShowcaseController {

    private final PlayerShowcaseService playerShowcaseService;

    public PlayerShowcaseController(PlayerShowcaseService playerShowcaseService) {
        this.playerShowcaseService = playerShowcaseService;
    }

    @GetMapping
    public ApiResponse<?> listPlayers() {
        return ApiResponse.ok(playerShowcaseService.listPlayers());
    }

    @GetMapping("/{id}")
    public ApiResponse<?> profile(@PathVariable("id") Long id) {
        return ApiResponse.ok(playerShowcaseService.getProfile(id));
    }
}
