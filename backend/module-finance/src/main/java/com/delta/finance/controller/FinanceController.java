package com.delta.finance.controller;

import com.delta.common.api.ApiResponse;
import com.delta.common.security.LoginUser;
import com.delta.finance.dto.ReviewWithdrawalRequest;
import com.delta.finance.dto.WithdrawRequest;
import com.delta.finance.service.FinanceService;
import com.delta.system.service.OperationLogService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private final FinanceService financeService;
    private final OperationLogService operationLogService;

    public FinanceController(FinanceService financeService, OperationLogService operationLogService) {
        this.financeService = financeService;
        this.operationLogService = operationLogService;
    }

    private void log(Authentication authentication, String action, String detailText) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        operationLogService.log(loginUser.userId(), loginUser.role(), action, detailText);
    }

    @GetMapping("/my-records")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> myRecords(Authentication authentication) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(financeService.myRecords(loginUser.userId()));
    }

    @PostMapping("/withdraw")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> withdraw(Authentication authentication, @Valid @RequestBody WithdrawRequest request) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        var result = financeService.withdraw(loginUser.userId(), request);
        log(authentication, "CREATE_WITHDRAW_REQUEST", "提交提现申请: #" + result.getId());
        return ApiResponse.ok(result);
    }

    @GetMapping("/withdraw/my")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> myWithdrawals(Authentication authentication) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(financeService.myWithdrawals(loginUser.userId()));
    }

    @GetMapping("/withdraw/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> pendingWithdrawals() {
        return ApiResponse.ok(financeService.pendingWithdrawals());
    }

    @PostMapping("/withdraw/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> reviewWithdrawal(Authentication authentication,
                                           @PathVariable("id") Long id,
                                           @RequestBody ReviewWithdrawalRequest request) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        var result = financeService.reviewWithdrawal(loginUser.userId(), id, request);
        log(authentication, request.approved() ? "APPROVE_WITHDRAW" : "REJECT_WITHDRAW", "审核提现: #" + id);
        return ApiResponse.ok(result);
    }

    @GetMapping("/boss-records")
    @PreAuthorize("hasRole('BOSS')")
    public ApiResponse<?> bossRecords(Authentication authentication) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(financeService.bossRecords(loginUser.userId()));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> statistics() {
        return ApiResponse.ok(financeService.statistics());
    }
}
