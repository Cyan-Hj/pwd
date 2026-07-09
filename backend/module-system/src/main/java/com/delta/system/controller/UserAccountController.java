package com.delta.system.controller;

import com.delta.common.api.ApiResponse;
import com.delta.common.exception.BusinessException;
import com.delta.common.security.LoginUser;
import com.delta.system.dto.UpdateNicknameRequest;
import com.delta.system.dto.UpdatePasswordRequest;
import com.delta.system.dto.UpdatePlayerDepositRequest;
import com.delta.system.dto.UpdateUserStatusRequest;
import com.delta.system.dto.UpdatePlayerProfileRequest;
import com.delta.system.dto.BossAdminUpdateRequest;
import com.delta.system.dto.AdjustBossBalanceRequest;
import com.delta.system.dto.CreateCustomerServiceRequest;
import com.delta.system.service.OperationLogService;
import com.delta.system.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserAccountController {

    private final UserAccountService userAccountService;
    private final PasswordEncoder passwordEncoder;
    private final OperationLogService operationLogService;

    public UserAccountController(UserAccountService userAccountService, PasswordEncoder passwordEncoder, OperationLogService operationLogService) {
        this.userAccountService = userAccountService;
        this.passwordEncoder = passwordEncoder;
        this.operationLogService = operationLogService;
    }

    private void log(Authentication authentication, String action, String detailText) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        operationLogService.log(loginUser.userId(), loginUser.role(), action, detailText);
    }

    @GetMapping("/users/me")
    public ApiResponse<?> me(Authentication authentication) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(userAccountService.toVO(userAccountService.getById(loginUser.userId())));
    }

    @PutMapping("/users/me/nickname")
    public ApiResponse<?> updateNickname(Authentication authentication, @Valid @RequestBody UpdateNicknameRequest body) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(userAccountService.toVO(userAccountService.updateNickname(loginUser, body.nickname())));
    }

    @PutMapping("/users/me/password")
    public ApiResponse<?> updatePassword(Authentication authentication, @Valid @RequestBody UpdatePasswordRequest body) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        if (body.password().matches(".*\\s+.*")) {
            throw new BusinessException("密码不能包含空格、Tab 或换行");
        }
        return ApiResponse.ok(userAccountService.toVO(userAccountService.updatePassword(loginUser.userId(), passwordEncoder.encode(body.password()))));
    }

    @PutMapping("/players/me/profile")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> updatePlayerProfile(Authentication authentication,
                                              @Valid @RequestBody UpdatePlayerProfileRequest request) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(userAccountService.toVO(userAccountService.updatePlayerProfile(loginUser, request)));
    }

    @GetMapping("/players/manage")
    @PreAuthorize("hasAnyRole('CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> pendingPlayers() {
        return ApiResponse.ok(userAccountService.listPendingPlayers());
    }

    @GetMapping("/players/options")
    @PreAuthorize("hasAnyRole('CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> activePlayers() {
        return ApiResponse.ok(userAccountService.listActivePlayers());
    }

    @GetMapping("/players/search")
    @PreAuthorize("hasAnyRole('PLAYER','CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> searchPlayers(@RequestParam String q) {
        return ApiResponse.ok(userAccountService.searchPlayers(q));
    }

    @GetMapping("/management/players")
    @PreAuthorize("hasAnyRole('CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> playerRows() {
        return ApiResponse.ok(userAccountService.listPlayers());
    }

    @GetMapping("/management/bosses")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> bossRows() {
        return ApiResponse.ok(userAccountService.listBosses());
    }

    @GetMapping("/management/customer-services")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> csRows() {
        return ApiResponse.ok(userAccountService.listCustomerServices());
    }

    @GetMapping("/management/cs-and-admin")
    @PreAuthorize("hasAnyRole('PLAYER','CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> dispatcherOptions() {
        return ApiResponse.ok(userAccountService.listDispatchers());
    }

    @PostMapping("/players/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> approvePlayer(Authentication authentication, @PathVariable("id") Long id) {
        var result = userAccountService.toVO(userAccountService.approvePlayer(id));
        log(authentication, "APPROVE_PLAYER", "通过陪玩师入驻: #" + id);
        return ApiResponse.ok(result);
    }

    @PutMapping("/management/{role}/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> updateUserStatus(Authentication authentication, @PathVariable("role") String role, @PathVariable("id") Long id, @Valid @RequestBody UpdateUserStatusRequest body) {
        var result = userAccountService.toVO(userAccountService.updateUserStatus(id, body.status()));
        log(authentication, "UPDATE_USER_STATUS", "切换账号状态: " + role + " #" + id + " -> " + body.status());
        return ApiResponse.ok(result);
    }

    @PutMapping("/management/players/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> updatePlayerAdmin(Authentication authentication, @PathVariable("id") Long id, @Valid @RequestBody UpdatePlayerProfileRequest request) {
        var result = userAccountService.toVO(userAccountService.updatePlayerAdmin(id, request));
        log(authentication, "UPDATE_PLAYER", "编辑陪玩资料: #" + id);
        return ApiResponse.ok(result);
    }

    @PutMapping("/management/players/{id}/deposit")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> updatePlayerDeposit(Authentication authentication, @PathVariable("id") Long id, @Valid @RequestBody UpdatePlayerDepositRequest body) {
        var result = userAccountService.toVO(userAccountService.updatePlayerDeposit(id, body.deposit()));
        log(authentication, "UPDATE_PLAYER_DEPOSIT", "调整陪玩押金: #" + id + " -> " + body.deposit());
        return ApiResponse.ok(result);
    }

    @PutMapping("/management/bosses/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> updateBossAdmin(Authentication authentication, @PathVariable("id") Long id, @Valid @RequestBody BossAdminUpdateRequest body) {
        var result = userAccountService.toVO(userAccountService.updateBossAdmin(id, body));
        log(authentication, "UPDATE_BOSS", "编辑老板资料: #" + id);
        return ApiResponse.ok(result);
    }

    @PutMapping("/management/bosses/{id}/balance")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> adjustBossBalance(Authentication authentication, @PathVariable("id") Long id, @Valid @RequestBody AdjustBossBalanceRequest body) {
        var result = userAccountService.toVO(userAccountService.adjustBossBalance(id, body.delta()));
        log(authentication, "ADJUST_BOSS_BALANCE", "调整老板余额: #" + id + " delta=" + body.delta());
        return ApiResponse.ok(result);
    }

    @PostMapping("/users/customer-service")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> createCustomerService(Authentication authentication, @Valid @RequestBody CreateCustomerServiceRequest request) {
        var result = userAccountService.toVO(userAccountService.createCustomerService(request));
        log(authentication, "CREATE_CUSTOMER_SERVICE", "创建客服账号: " + request.phone());
        return ApiResponse.ok(result);
    }
}
