package com.juitlearn.example.googlelogin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.juitlearn.example.googlelogin.entity.AppUser;
import com.juitlearn.example.googlelogin.entity.LoginLog;
import com.juitlearn.example.googlelogin.repository.AppUserRepository;
import com.juitlearn.example.googlelogin.repository.LoginLogRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * AppUserService 單元測試：用 Mockito 取代 Repository，不需要 MySQL、也不需要 Google 帳號。
 * 重點是「第一次登入建立使用者」「管理員 Email 取得 ADMIN 角色」「每次登入都寫一筆紀錄」。
 */
class AppUserServiceTest {

    /** 假的使用者 Repository。 */
    private AppUserRepository userRepository;

    /** 假的登入紀錄 Repository。 */
    private LoginLogRepository logRepository;

    /** 被測物件，管理員 Email 設定為 admin@example.com。 */
    private AppUserService service;

    /** 每個測試前建立假的 Repository 與被測物件。 */
    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(AppUserRepository.class);
        logRepository = Mockito.mock(LoginLogRepository.class);
        when(userRepository.save(any(AppUser.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new AppUserService(userRepository, logRepository, List.of(" Admin@Example.com "));
    }

    /** 第一次登入：建立新使用者，角色是 USER，並寫入一筆登入紀錄。 */
    @Test
    void firstLoginCreatesUserWithUserRole() {
        when(userRepository.findByGoogleSub("sub-1")).thenReturn(Optional.empty());

        AppUser user = service.recordLogin("sub-1", "a@example.com", "小明", "http://pic");

        assertThat(user.getRole()).isEqualTo(AppUserService.ROLE_USER);
        assertThat(user.getCreatedAt()).isNotNull();
        verify(logRepository).save(any(LoginLog.class));
    }

    /** Email 在管理員名單內（不分大小寫、忽略前後空白）時，角色是 ADMIN。 */
    @Test
    void adminEmailGetsAdminRole() {
        when(userRepository.findByGoogleSub("sub-2")).thenReturn(Optional.empty());

        AppUser user = service.recordLogin("sub-2", "ADMIN@example.com", "管理員", null);

        assertThat(user.getRole()).isEqualTo(AppUserService.ROLE_ADMIN);
    }

    /** 再次登入：更新既有使用者的資料與最後登入時間，不會建立第二個使用者。 */
    @Test
    void secondLoginUpdatesExistingUser() {
        AppUser existing = new AppUser();
        existing.setGoogleSub("sub-3");
        existing.setEmail("old@example.com");
        existing.setRole(AppUserService.ROLE_USER);
        LocalDateTime created = LocalDateTime.of(2024, 1, 1, 0, 0);
        existing.setCreatedAt(created);
        existing.setLastLoginAt(created);
        when(userRepository.findByGoogleSub("sub-3")).thenReturn(Optional.of(existing));

        AppUser user = service.recordLogin("sub-3", "new@example.com", "新名字", null);

        assertThat(user).isSameAs(existing);
        assertThat(user.getEmail()).isEqualTo("new@example.com");
        assertThat(user.getCreatedAt()).isEqualTo(created);
        assertThat(user.getLastLoginAt()).isAfter(created);
    }

    /** 已經是 ADMIN 的使用者，之後用非管理員名單的 Email 登入，角色維持原值（不會被降級）。 */
    @Test
    void existingRoleIsKeptWhenEmailNotInAdminList() {
        AppUser existing = new AppUser();
        existing.setGoogleSub("sub-4");
        existing.setRole(AppUserService.ROLE_ADMIN);
        existing.setCreatedAt(LocalDateTime.now());
        when(userRepository.findByGoogleSub("sub-4")).thenReturn(Optional.of(existing));

        AppUser user = service.recordLogin("sub-4", "someone@example.com", "某人", null);

        assertThat(user.getRole()).isEqualTo(AppUserService.ROLE_ADMIN);
    }

    /** 登入紀錄會關聯到該使用者。 */
    @Test
    void loginLogReferencesUser() {
        when(userRepository.findByGoogleSub("sub-5")).thenReturn(Optional.empty());

        AppUser user = service.recordLogin("sub-5", "e@example.com", "E", null);

        ArgumentCaptor<LoginLog> captor = ArgumentCaptor.forClass(LoginLog.class);
        verify(logRepository).save(captor.capture());
        assertThat(captor.getValue().getUser()).isSameAs(user);
        assertThat(captor.getValue().getLoginAt()).isNotNull();
        verify(userRepository, never()).deleteById(any());
    }
}
