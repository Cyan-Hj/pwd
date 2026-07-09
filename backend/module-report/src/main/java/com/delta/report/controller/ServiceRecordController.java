package com.delta.report.controller;

import com.delta.common.api.ApiResponse;
import com.delta.common.security.LoginUser;
import com.delta.report.dto.AuditServiceRecordRequest;
import com.delta.report.dto.CreateServiceRecordRequest;
import com.delta.report.dto.UpdateServiceRecordRequest;
import com.delta.report.service.ServiceRecordService;
import com.delta.system.enums.UserRole;
import com.delta.system.service.OperationLogService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/service-records")
public class ServiceRecordController {

    private final ServiceRecordService serviceRecordService;
    private final OperationLogService operationLogService;

    public ServiceRecordController(ServiceRecordService serviceRecordService, OperationLogService operationLogService) {
        this.serviceRecordService = serviceRecordService;
        this.operationLogService = operationLogService;
    }

    private void log(Authentication authentication, String action, String detailText) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        operationLogService.log(loginUser.userId(), loginUser.role(), action, detailText);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLAYER','CUSTOMER_SERVICE')")
    public ApiResponse<?> create(Authentication authentication,
                                 @Valid @RequestBody CreateServiceRecordRequest request) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        var result = serviceRecordService.create(loginUser.userId(), UserRole.valueOf(loginUser.role()), request);
        log(authentication, "CREATE_SERVICE_RECORD", "提交报单: " + result.getOrderNo());
        return ApiResponse.ok(result);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PLAYER')")
    public ApiResponse<?> my(Authentication authentication) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(serviceRecordService.myRecords(loginUser.userId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLAYER','CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> detail(Authentication authentication, @PathVariable("id") Long id) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(serviceRecordService.getDetail(loginUser.userId(), UserRole.valueOf(loginUser.role()), id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLAYER','CUSTOMER_SERVICE')")
    public ApiResponse<?> updateRejected(Authentication authentication,
                                         @PathVariable("id") Long id,
                                         @Valid @RequestBody UpdateServiceRecordRequest request) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        var result = serviceRecordService.updateRejected(loginUser.userId(), UserRole.valueOf(loginUser.role()), id, request);
        log(authentication, "UPDATE_SERVICE_RECORD", "重提报单: " + result.getOrderNo());
        return ApiResponse.ok(result);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> listAll() {
        return ApiResponse.ok(serviceRecordService.listAll());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> pending() {
        return ApiResponse.ok(serviceRecordService.pendingRecords());
    }

    @PostMapping("/{id}/audit")
    @PreAuthorize("hasAnyRole('CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> audit(Authentication authentication,
                                @PathVariable("id") Long id,
                                @RequestBody AuditServiceRecordRequest request) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        var result = serviceRecordService.audit(loginUser.userId(), request, id);
        log(authentication, request.approved() ? "APPROVE_SERVICE_RECORD" : "REJECT_SERVICE_RECORD", "审核报单: " + result.getOrderNo());
        return ApiResponse.ok(result);
    }

    @PostMapping("/batch-audit")
    @PreAuthorize("hasAnyRole('CUSTOMER_SERVICE','ADMIN')")
    public ApiResponse<?> batchAudit(Authentication authentication, @RequestBody List<Long> ids) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return ApiResponse.ok(serviceRecordService.batchApprove(loginUser.userId(), ids));
    }
}
