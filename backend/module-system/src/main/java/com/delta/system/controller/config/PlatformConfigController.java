package com.delta.system.controller.config;

import com.delta.common.api.ApiResponse;
import com.delta.system.dto.EscortServiceItemRequest;
import com.delta.system.dto.PlatformConfigBundle;
import com.delta.system.dto.ReviewTagRequest;
import com.delta.system.dto.ServiceLevelRequest;
import com.delta.system.dto.ServiceTypeRequest;
import com.delta.system.service.OperationLogService;
import com.delta.system.service.config.PlatformConfigService;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform")
public class PlatformConfigController {

    private final PlatformConfigService platformConfigService;
    private final OperationLogService operationLogService;

    public PlatformConfigController(PlatformConfigService platformConfigService, OperationLogService operationLogService) {
        this.platformConfigService = platformConfigService;
        this.operationLogService = operationLogService;
    }

    private void log(org.springframework.security.core.Authentication authentication, String action, String detailText) {
        com.delta.common.security.LoginUser loginUser = (com.delta.common.security.LoginUser) authentication.getPrincipal();
        operationLogService.log(loginUser.userId(), loginUser.role(), action, detailText);
    }

    // ---- Levels ----

    @GetMapping("/levels")
    public ApiResponse<?> levels(@RequestParam(name = "gameName", required = false) String gameName) {
        return ApiResponse.ok(platformConfigService.listLevels(gameName));
    }

    @PostMapping("/levels")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> createLevel(org.springframework.security.core.Authentication authentication, @RequestBody ServiceLevelRequest request) {
        var result = platformConfigService.saveLevel(null, request);
        log(authentication, "CREATE_SERVICE_LEVEL", "新增服务等级: " + request.levelName());
        return ApiResponse.ok(result);
    }

    @PutMapping("/levels/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> updateLevel(org.springframework.security.core.Authentication authentication, @PathVariable("id") Long id, @RequestBody ServiceLevelRequest request) {
        var result = platformConfigService.saveLevel(id, request);
        log(authentication, "UPDATE_SERVICE_LEVEL", "编辑服务等级: #" + id + " / " + request.levelName());
        return ApiResponse.ok(result);
    }

    @DeleteMapping("/levels/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> deleteLevel(org.springframework.security.core.Authentication authentication, @PathVariable("id") Long id) {
        platformConfigService.deleteLevel(id);
        log(authentication, "DELETE_SERVICE_LEVEL", "删除服务等级: #" + id);
        return ApiResponse.ok();
    }

    // ---- Service Types ----

    @GetMapping("/service-types")
    public ApiResponse<?> serviceTypes() {
        return ApiResponse.ok(platformConfigService.listServiceTypes());
    }

    @PostMapping("/service-types")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> createServiceType(org.springframework.security.core.Authentication authentication, @RequestBody ServiceTypeRequest request) {
        var result = platformConfigService.saveServiceType(null, request);
        log(authentication, "CREATE_SERVICE_TYPE", "新增服务类型: " + request.typeName());
        return ApiResponse.ok(result);
    }

    @PutMapping("/service-types/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> updateServiceType(org.springframework.security.core.Authentication authentication, @PathVariable("id") Long id, @RequestBody ServiceTypeRequest request) {
        var result = platformConfigService.saveServiceType(id, request);
        log(authentication, "UPDATE_SERVICE_TYPE", "编辑服务类型: #" + id + " / " + request.typeName());
        return ApiResponse.ok(result);
    }

    // ---- Review Tags ----

    @GetMapping("/review-tags")
    public ApiResponse<?> reviewTags() {
        return ApiResponse.ok(platformConfigService.listReviewTags());
    }

    @PostMapping("/review-tags")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> createReviewTag(org.springframework.security.core.Authentication authentication, @RequestBody ReviewTagRequest request) {
        var result = platformConfigService.saveReviewTag(null, request);
        log(authentication, "CREATE_REVIEW_TAG", "新增评价标签: " + request.tagName());
        return ApiResponse.ok(result);
    }

    @PutMapping("/review-tags/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> updateReviewTag(org.springframework.security.core.Authentication authentication, @PathVariable("id") Long id, @RequestBody ReviewTagRequest request) {
        var result = platformConfigService.saveReviewTag(id, request);
        log(authentication, "UPDATE_REVIEW_TAG", "编辑评价标签: #" + id + " / " + request.tagName());
        return ApiResponse.ok(result);
    }

    // ---- Escort Items ----

    @GetMapping("/escort-items")
    public ApiResponse<?> escortItems(@RequestParam(name = "gameName", required = false) String gameName) {
        return ApiResponse.ok(platformConfigService.listEscortItems(gameName));
    }

    @PostMapping("/escort-items")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> createEscortItem(org.springframework.security.core.Authentication authentication, @RequestBody EscortServiceItemRequest request) {
        var result = platformConfigService.saveEscortItem(null, request);
        log(authentication, "CREATE_ESCORT_ITEM", "新增护航服务项目: " + request.itemName());
        return ApiResponse.ok(result);
    }

    @PutMapping("/escort-items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> updateEscortItem(org.springframework.security.core.Authentication authentication, @PathVariable("id") Long id, @RequestBody EscortServiceItemRequest request) {
        var result = platformConfigService.saveEscortItem(id, request);
        log(authentication, "UPDATE_ESCORT_ITEM", "编辑护航服务项目: #" + id + " / " + request.itemName());
        return ApiResponse.ok(result);
    }

    @DeleteMapping("/escort-items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> deleteEscortItem(org.springframework.security.core.Authentication authentication, @PathVariable("id") Long id) {
        platformConfigService.deleteEscortItem(id);
        log(authentication, "DELETE_ESCORT_ITEM", "删除护航服务项目: #" + id);
        return ApiResponse.ok();
    }

    // ---- System Config ----

    @GetMapping("/config")
    public ApiResponse<?> config(@RequestParam("key") String key) {
        return ApiResponse.ok(Map.of("key", key, "value", platformConfigService.getConfigValue(key)));
    }

    @GetMapping("/bundle")
    public ApiResponse<?> bundle() {
        return ApiResponse.ok(platformConfigService.getBundle());
    }

    @PutMapping("/bundle")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> updateBundle(org.springframework.security.core.Authentication authentication, @RequestBody PlatformConfigBundle bundle) {
        var result = platformConfigService.updateBundle(bundle);
        log(authentication, "UPDATE_PLATFORM_BUNDLE", "更新平台设置");
        return ApiResponse.ok(result);
    }
}
