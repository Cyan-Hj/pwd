package com.delta.system.service;

import com.delta.common.exception.BusinessException;
import com.delta.common.security.LoginUser;
import com.delta.system.dto.BossAdminUpdateRequest;
import com.delta.system.dto.CreateCustomerServiceRequest;
import com.delta.system.dto.PlayerOption;
import com.delta.system.dto.UpdatePlayerProfileRequest;
import com.delta.system.dto.UserManagementRow;
import com.delta.system.entity.UserAccount;
import com.delta.system.vo.UserProfileVO;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 对外统一门面：适配旧 Controller 引用，底层已拆分工到各领域 Service。
 * 短期让 Controller 继续引用这一个类，避免控制器大面积修改。
 */
@Service
public class UserAccountService {

    private final UserProfileService userProfileService;
    private final PlayerAccountService playerAccountService;
    private final BossAccountService bossAccountService;
    private final AdminUserManagementService adminUserManagementService;
    private final CustomerServiceAccountService customerServiceAccountService;
    private final UserQueryService userQueryService;

    public UserAccountService(UserProfileService userProfileService,
                              PlayerAccountService playerAccountService,
                              BossAccountService bossAccountService,
                              AdminUserManagementService adminUserManagementService,
                              CustomerServiceAccountService customerServiceAccountService,
                              UserQueryService userQueryService) {
        this.userProfileService = userProfileService;
        this.playerAccountService = playerAccountService;
        this.bossAccountService = bossAccountService;
        this.adminUserManagementService = adminUserManagementService;
        this.customerServiceAccountService = customerServiceAccountService;
        this.userQueryService = userQueryService;
    }

    public UserAccount getById(Long id)                            { return userProfileService.getById(id); }
    public UserAccount getByPhone(String phone)                    { return userProfileService.getByPhone(phone); }
    public UserAccount updateNickname(LoginUser lu, String n)      { return userProfileService.updateNickname(lu, n); }
    public UserAccount updatePassword(Long uid, String pwd)        { return userProfileService.updatePassword(uid, pwd); }

    public List<UserAccount> listPendingPlayers()                { return playerAccountService.listPendingPlayers(); }
    public UserAccount approvePlayer(Long uid)                     { return playerAccountService.approvePlayer(uid); }
    public UserAccount updatePlayerProfile(LoginUser lu, UpdatePlayerProfileRequest r) { return playerAccountService.updatePlayerProfile(lu, r); }
    public UserAccount updatePlayerAdmin(Long tid, UpdatePlayerProfileRequest r)       { return playerAccountService.updatePlayerAdmin(tid, r); }

    public UserAccount updateBossAdmin(Long tid, BossAdminUpdateRequest r)             { return bossAccountService.updateBossAdmin(tid, r); }
    public UserAccount adjustBossBalance(Long tid, BigDecimal d)                      { return bossAccountService.adjustBossBalance(tid, d); }

    public UserAccount updateUserStatus(Long tid, String s)       { return adminUserManagementService.updateUserStatus(tid, s); }
    public UserAccount updatePlayerDeposit(Long tid, BigDecimal d) { return adminUserManagementService.updatePlayerDeposit(tid, d); }

    public UserAccount createCustomerService(CreateCustomerServiceRequest r)           { return customerServiceAccountService.createCustomerService(r); }

    public List<PlayerOption> listActivePlayers()                  { return userQueryService.listActivePlayers(); }
    public List<UserManagementRow> listPlayers()                   { return userQueryService.listPlayers(); }
    public List<UserManagementRow> listBosses()                    { return userQueryService.listBosses(); }
    public List<PlayerOption> searchPlayers(String q)                 { return userQueryService.searchPlayers(q); }
    public List<PlayerOption> listDispatchers()                    { return userQueryService.listDispatchers(); }
    public List<UserManagementRow> listCustomerServices()          { return userQueryService.listCustomerServices(); }
    public UserProfileVO toVO(UserAccount user)                    { return userQueryService.toVO(user); }
}
