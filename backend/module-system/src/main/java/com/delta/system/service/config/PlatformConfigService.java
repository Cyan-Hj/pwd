package com.delta.system.service.config;

import com.delta.common.exception.BusinessException;
import com.delta.system.dto.EscortServiceItemRequest;
import com.delta.system.dto.PlatformConfigBundle;
import com.delta.system.dto.ReviewTagRequest;
import com.delta.system.dto.ServiceLevelRequest;
import com.delta.system.dto.ServiceTypeRequest;
import com.delta.system.entity.config.EscortServiceItem;
import com.delta.system.entity.config.ReviewTagConfig;
import com.delta.system.entity.config.ServiceLevel;
import com.delta.system.entity.config.ServiceTypeConfig;
import com.delta.system.entity.config.SystemConfig;
import com.delta.system.repository.config.EscortServiceItemRepository;
import com.delta.system.repository.config.ReviewTagConfigRepository;
import com.delta.system.repository.config.ServiceLevelRepository;
import com.delta.system.repository.config.ServiceTypeConfigRepository;
import com.delta.system.repository.config.SystemConfigRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformConfigService {

    private final SystemConfigRepository systemConfigRepository;
    private final ServiceLevelRepository serviceLevelRepository;
    private final ServiceTypeConfigRepository serviceTypeConfigRepository;
    private final ReviewTagConfigRepository reviewTagConfigRepository;
    private final EscortServiceItemRepository escortServiceItemRepository;

    public PlatformConfigService(SystemConfigRepository systemConfigRepository,
                                 ServiceLevelRepository serviceLevelRepository,
                                 ServiceTypeConfigRepository serviceTypeConfigRepository,
                                 ReviewTagConfigRepository reviewTagConfigRepository,
                                 EscortServiceItemRepository escortServiceItemRepository) {
        this.systemConfigRepository = systemConfigRepository;
        this.serviceLevelRepository = serviceLevelRepository;
        this.serviceTypeConfigRepository = serviceTypeConfigRepository;
        this.reviewTagConfigRepository = reviewTagConfigRepository;
        this.escortServiceItemRepository = escortServiceItemRepository;
    }

    // ---- Levels ----

    public List<ServiceLevel> listLevels(String gameName) {
        if (gameName != null && !gameName.isBlank()) {
            return serviceLevelRepository.findByGameName(gameName);
        }
        return serviceLevelRepository.findAll();
    }

    @Transactional
    public ServiceLevel saveLevel(Long id, ServiceLevelRequest request) {
        ServiceLevel level = id == null ? new ServiceLevel() : serviceLevelRepository.findById(id).orElseGet(ServiceLevel::new);
        level.setGameName(request.gameName());
        level.setLevelName(request.levelName());
        level.setDefaultPrice(request.defaultPrice());
        level.setIcon(request.icon());
        level.setSortOrder(request.sortOrder());
        level.setEnabled(request.enabled());
        return serviceLevelRepository.save(level);
    }

    @Transactional
    public void deleteLevel(Long id) {
        if (!serviceLevelRepository.existsById(id)) {
            throw new BusinessException("等级不存在");
        }
        serviceLevelRepository.deleteById(id);
    }

    // ---- Service Types ----

    public List<ServiceTypeConfig> listServiceTypes() {
        return serviceTypeConfigRepository.findAll();
    }

    @Transactional
    public ServiceTypeConfig saveServiceType(Long id, ServiceTypeRequest request) {
        ServiceTypeConfig type = id == null ? new ServiceTypeConfig() : serviceTypeConfigRepository.findById(id).orElseGet(ServiceTypeConfig::new);
        type.setTypeName(request.typeName());
        type.setSortOrder(request.sortOrder());
        type.setEnabled(request.enabled());
        return serviceTypeConfigRepository.save(type);
    }

    // ---- Review Tags ----

    public List<ReviewTagConfig> listReviewTags() {
        return reviewTagConfigRepository.findAll();
    }

    @Transactional
    public ReviewTagConfig saveReviewTag(Long id, ReviewTagRequest request) {
        ReviewTagConfig tag = id == null ? new ReviewTagConfig() : reviewTagConfigRepository.findById(id).orElseGet(ReviewTagConfig::new);
        tag.setTagName(request.tagName());
        tag.setSortOrder(request.sortOrder());
        tag.setEnabled(request.enabled());
        return reviewTagConfigRepository.save(tag);
    }

    // ---- Escort Items ----

    public List<EscortServiceItem> listEscortItems(String gameName) {
        if (gameName != null && !gameName.isBlank()) {
            return escortServiceItemRepository.findByEnabledTrueAndGameNameOrderBySortOrder(gameName);
        }
        return escortServiceItemRepository.findByEnabledTrueOrderBySortOrder();
    }

    @Transactional
    public EscortServiceItem saveEscortItem(Long id, EscortServiceItemRequest request) {
        EscortServiceItem item = id == null ? new EscortServiceItem() : escortServiceItemRepository.findById(id).orElseGet(EscortServiceItem::new);
        item.setGameName(request.gameName());
        item.setItemName(request.itemName());
        item.setDefaultPrice(request.defaultPrice());
        item.setSortOrder(request.sortOrder());
        item.setEnabled(request.enabled());
        return escortServiceItemRepository.save(item);
    }

    @Transactional
    public void deleteEscortItem(Long id) {
        if (!escortServiceItemRepository.existsById(id)) {
            throw new BusinessException("护航项目不存在");
        }
        escortServiceItemRepository.deleteById(id);
    }

    // ---- System Config ----

    public String getConfigValue(String key) {
        return systemConfigRepository.findByConfigKey(key)
                .map(SystemConfig::getConfigValue)
                .orElseThrow(() -> new BusinessException("系统配置不存在: " + key));
    }

    public PlatformConfigBundle getBundle() {
        return new PlatformConfigBundle(
                getConfigValue("platform.name"),
                getConfigValue("platform.support_wechat"),
                getConfigValue("platform.support_phone"),
                new BigDecimal(getConfigValue("platform.fee_rate"))
        );
    }

    @Transactional
    public PlatformConfigBundle updateBundle(PlatformConfigBundle bundle) {
        saveConfig("platform.name", "平台名称", bundle.platformName());
        saveConfig("platform.support_wechat", "客服微信", bundle.supportWechat());
        saveConfig("platform.support_phone", "客服电话", bundle.supportPhone());
        saveConfig("platform.fee_rate", "平台费率", bundle.feeRate().toPlainString());
        return getBundle();
    }

    private void saveConfig(String key, String name, String value) {
        SystemConfig config = systemConfigRepository.findByConfigKey(key).orElseGet(SystemConfig::new);
        config.setConfigKey(key);
        config.setConfigName(name);
        config.setConfigValue(value);
        systemConfigRepository.save(config);
    }
}
