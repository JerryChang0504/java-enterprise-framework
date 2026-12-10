package com.juitlearn.example.totp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.juitlearn.example.totp.entity.AppUser;
import com.juitlearn.example.totp.repository.AppUserRepository;

/**
 * 使用者業務邏輯：查詢、啟用與停用 TOTP。
 */
@Service
public class UserService {

    /** 使用者資料存取 */
    private final AppUserRepository userRepository;

    /**
     * 建構子注入。
     *
     * @param userRepository 使用者資料存取
     */
    public UserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 依帳號取得使用者，找不到視為錯誤。
     *
     * @param username 登入帳號
     * @return 使用者
     * @throws IllegalStateException 查無此帳號時拋出
     */
    @Transactional(readOnly = true)
    public AppUser getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("查無使用者：" + username));
    }

    /**
     * 啟用 TOTP：儲存密鑰並標記為已啟用。呼叫前必須已驗證過使用者能產生正確的動態碼。
     *
     * @param username 登入帳號
     * @param secret   已驗證可用的 TOTP 密鑰
     */
    @Transactional
    public void enableTotp(String username, String secret) {
        AppUser user = getByUsername(username);
        user.setTotpSecret(secret);
        user.setTotpEnabled(true);
        userRepository.save(user);
    }

    /**
     * 停用 TOTP：清除密鑰並標記為未啟用。
     *
     * @param username 登入帳號
     */
    @Transactional
    public void disableTotp(String username) {
        AppUser user = getByUsername(username);
        user.setTotpSecret(null);
        user.setTotpEnabled(false);
        userRepository.save(user);
    }
}
