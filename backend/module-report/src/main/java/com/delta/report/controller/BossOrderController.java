package com.delta.report.controller;

import com.delta.common.api.ApiResponse;
import com.delta.common.security.LoginUser;
import com.delta.report.service.ServiceRecordService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class BossOrderController {

    private final ServiceRecordService serviceRecordService;

    public BossOrderController(ServiceRecordService serviceRecordService) {
        this.serviceRecordService = serviceRecordService;
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('BOSS')")
    public ApiResponse<?> myOrders(Authentication authentication) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(serviceRecordService.bossOrders(loginUser.userId()));
    }
}
