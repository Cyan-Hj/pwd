package com.delta.system.service;

import com.delta.system.dto.PlayerOption;
import com.delta.system.dto.UserManagementRow;
import com.delta.system.entity.UserAccount;
import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import com.delta.system.repository.UserAccountRepository;
import com.delta.system.vo.UserProfileVO;
import java.util.List;
import org.springframework.stereotype.Service;

/** 管理后台用户查询列表（不承载写入） */
@Service
public class UserQueryService {

    private final UserAccountRepository userAccountRepository;

    public UserQueryService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public List<PlayerOption> listActivePlayers() {
        return userAccountRepository.findByRoleAndStatus(UserRole.PLAYER, UserStatus.ACTIVE).stream()
                .map(user -> new PlayerOption(user.getId(), user.getNickname(), user.getPhone(), user.getPlayerNo()))
                .toList();
    }

    public List<UserManagementRow> listPlayers() {
        return userAccountRepository.findByRole(UserRole.PLAYER).stream().map(this::toRow).toList();
    }

    public List<UserManagementRow> listBosses() {
        return userAccountRepository.findByRole(UserRole.BOSS).stream().map(this::toRow).toList();
    }

    public List<UserManagementRow> listCustomerServices() {
        return userAccountRepository.findByRole(UserRole.CUSTOMER_SERVICE).stream().map(this::toRow).toList();
    }

    public List<PlayerOption> searchPlayers(String query) {
        return userAccountRepository.searchPlayers(query).stream()
                .map(user -> new PlayerOption(user.getId(), user.getNickname(), user.getPhone(), user.getPlayerNo()))
                .toList();
    }

    public List<PlayerOption> listDispatchers() {
        return userAccountRepository.findByRoleIn(List.of(UserRole.CUSTOMER_SERVICE, UserRole.ADMIN)).stream()
                .map(user -> new PlayerOption(user.getId(), user.getNickname(), user.getPhone(), user.getPlayerNo()))
                .toList();
    }

    public UserProfileVO toVO(UserAccount user) {
        return new UserProfileVO(
                user.getId(), user.getPhone(), user.getNickname(), user.getRole().name(), user.getStatus().name(),
                user.getPlayerNo(), user.getLevelName(), user.getPricePerHour(), user.getServiceRegion(),
                user.getServiceTags(), user.getAvailableHours(), user.getGender(), user.getBio(), user.getOnlineStatus(),
                user.getTotalOrders(), user.getTotalIncome(), user.getAvailableBalance(), user.getRating(),
                user.getDeposit(), user.getVipLevel(), user.getCustomerCategory(), user.getTotalConsumption(), user.getRemark()
        );
    }

    private UserManagementRow toRow(UserAccount user) {
        return new UserManagementRow(
                user.getId(), user.getPhone(), user.getNickname(), user.getRole().name(), user.getStatus().name(),
                user.getPlayerNo(), user.getLevelName(), user.getPricePerHour(), user.getServiceRegion(),
                user.getServiceTags(), user.getAvailableHours(), user.getGender(), user.getBio(), user.getOnlineStatus(),
                user.getTotalOrders(), user.getTotalIncome(), user.getAvailableBalance(), user.getRating(),
                user.getDeposit(), user.getVipLevel(), user.getCustomerCategory(), user.getTotalConsumption(), user.getRemark()
        );
    }
}
