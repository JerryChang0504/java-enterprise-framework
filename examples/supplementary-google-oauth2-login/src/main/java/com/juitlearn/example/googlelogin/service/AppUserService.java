package com.juitlearn.example.googlelogin.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.juitlearn.example.googlelogin.entity.AppUser;
import com.juitlearn.example.googlelogin.entity.LoginLog;
import com.juitlearn.example.googlelogin.repository.AppUserRepository;
import com.juitlearn.example.googlelogin.repository.LoginLogRepository;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 使用者業務邏輯：Google 登入成功後建立／更新本地使用者並寫入登入紀錄。
 */
@Service
public class AppUserService {

    /** 角色常數：管理員 */
    public static final String ROLE_ADMIN = "ADMIN";

    /** 角色常數：一般使用者 */
    public static final String ROLE_USER = "USER";

    /** 使用者資料存取 */
    private final AppUserRepository userRepository;

    /** 登入紀錄資料存取 */
    private final LoginLogRepository logRepository;

    /** 設定檔 app.admin-emails：這些 Email 登入後會成為 ADMIN（已轉小寫） */
    private final List<String> adminEmails;

    /**
     * 建構子注入。
     *
     * @param userRepository 使用者資料存取
     * @param logRepository  登入紀錄資料存取
     * @param adminEmails    管理員 Email 清單（逗號分隔的設定值）
     */
    public AppUserService(AppUserRepository userRepository, LoginLogRepository logRepository,
                          @Value("${app.admin-emails}") List<String> adminEmails) {
        this.userRepository = userRepository;
        this.logRepository = logRepository;
        this.adminEmails = adminEmails.stream().map(e -> e.trim().toLowerCase()).toList();
    }

    /**
     * 記錄一次 Google 登入：以 sub 判斷是否為新使用者。
     * 新使用者建立一筆 app_user；舊使用者更新姓名、頭像與最近登入時間；兩者都會新增一筆 login_log。
     *
     * @param googleSub  ID Token 的 sub（Google 帳號唯一識別碼）
     * @param email      Google 帳號 Email
     * @param name       顯示名稱
     * @param pictureUrl 大頭貼網址
     * @return 儲存後的使用者
     */
    @Transactional
    public AppUser recordLogin(String googleSub, String email, String name, String pictureUrl) {
        LocalDateTime now = LocalDateTime.now();
        AppUser user = userRepository.findByGoogleSub(googleSub).orElseGet(() -> {
            AppUser created = new AppUser();
            created.setGoogleSub(googleSub);
            created.setCreatedAt(now);
            return created;
        });
        user.setEmail(email);
        user.setName(name);
        user.setPictureUrl(pictureUrl);
        user.setRole(resolveRole(user, email));
        user.setLastLoginAt(now);
        user = userRepository.save(user);

        LoginLog log = new LoginLog();
        log.setUser(user);
        log.setLoginAt(now);
        fillRequestInfo(log);
        logRepository.save(log);
        return user;
    }

    /**
     * 決定使用者角色：Email 在白名單內為 ADMIN；否則保留既有角色（資料庫手動調整過的 ADMIN 不被覆蓋），新使用者為 USER。
     *
     * @param user  使用者（新建立者 role 為 null）
     * @param email Google 帳號 Email
     * @return ADMIN 或 USER
     */
    private String resolveRole(AppUser user, String email) {
        if (email != null && adminEmails.contains(email.toLowerCase())) {
            return ROLE_ADMIN;
        }
        return user.getRole() != null ? user.getRole() : ROLE_USER;
    }

    /**
     * 從目前的 HTTP 請求取得來源 IP 與 User-Agent，填入登入紀錄。
     *
     * @param log 要填入資訊的登入紀錄
     */
    private void fillRequestInfo(LoginLog log) {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            HttpServletRequest request = servletAttrs.getRequest();
            log.setIpAddress(request.getRemoteAddr());
            String ua = request.getHeader("User-Agent");
            log.setUserAgent(ua != null && ua.length() > 255 ? ua.substring(0, 255) : ua);
        }
    }

    /**
     * 依 Google sub 查詢使用者。
     *
     * @param googleSub ID Token 的 sub
     * @return 找到則回傳使用者，否則為空
     */
    @Transactional(readOnly = true)
    public Optional<AppUser> findByGoogleSub(String googleSub) {
        return userRepository.findByGoogleSub(googleSub);
    }

    /**
     * 查詢所有使用者。
     *
     * @return 使用者清單
     */
    @Transactional(readOnly = true)
    public List<AppUser> findAll() {
        return userRepository.findAll();
    }

    /**
     * 查詢某位使用者的登入紀錄（新到舊）。
     *
     * @param userId 使用者主鍵
     * @return 登入紀錄清單
     */
    @Transactional(readOnly = true)
    public List<LoginLog> findLogsByUserId(Long userId) {
        return logRepository.findByUserIdOrderByLoginAtDesc(userId);
    }

    /**
     * 查詢最近 20 筆登入紀錄（全部使用者）。
     *
     * @return 登入紀錄清單
     */
    @Transactional(readOnly = true)
    public List<LoginLog> findRecentLogs() {
        return logRepository.findTop20ByOrderByLoginAtDesc();
    }
}
