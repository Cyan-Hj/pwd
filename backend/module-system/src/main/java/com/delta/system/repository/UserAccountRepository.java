package com.delta.system.repository;

import com.delta.system.entity.UserAccount;
import com.delta.system.enums.UserRole;
import com.delta.system.enums.UserStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByPhone(String phone);

    List<UserAccount> findByRoleAndStatus(UserRole role, UserStatus status);

    List<UserAccount> findByRole(UserRole role);

    @Query("SELECT u FROM UserAccount u WHERE u.role = 'PLAYER' AND u.status = 'ACTIVE' AND (u.playerNo LIKE %:q% OR u.nickname LIKE %:q%)")
    List<UserAccount> searchPlayers(@Param("q") String q);

    List<UserAccount> findByRoleIn(List<UserRole> roles);
}
