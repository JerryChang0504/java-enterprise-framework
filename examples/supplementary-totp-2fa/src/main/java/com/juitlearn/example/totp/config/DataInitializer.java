package com.juitlearn.example.totp.config;

import java.time.LocalDateTime;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.juitlearn.example.totp.entity.AppUser;
import com.juitlearn.example.totp.repository.AppUserRepository;

/**
 * 啟動時建立初始測試使用者（需要用 BCrypt 雜湊密碼，所以不放在 SQL 腳本裡）。
 *
 * <ul>
 *   <li>alice：尚未啟用 TOTP，登入後可到「設定雙因素認證」自己綁定</li>
 *   <li>bob：已啟用 TOTP，密鑰固定為 {@link #BOB_TOTP_SECRET}，方便學員直接測試登入第二步</li>
 * </ul>
 */
@Component
public class DataInitializer implements ApplicationRunner {

    /** 示範使用者的共用密碼（僅供示範） */
    public static final String DEMO_PASSWORD = "password123";

    /** bob 預先綁定的 TOTP 密鑰（Base32）；手動加入 Authenticator 即可產生對應動態碼 */
    public static final String BOB_TOTP_SECRET = "JBSWY3DPEHPK3PXP";

    /** 使用者資料存取 */
    private final AppUserRepository userRepository;

    /** 密碼雜湊器 */
    private final PasswordEncoder passwordEncoder;

    /**
     * 建構子注入。
     *
     * @param userRepository  使用者資料存取
     * @param passwordEncoder 密碼雜湊器
     */
    public DataInitializer(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 應用啟動完成後建立示範使用者。
     *
     * @param args 啟動參數（未使用）
     */
    @Override
    public void run(ApplicationArguments args) {
        userRepository.save(newUser("alice", null, false));
        userRepository.save(newUser("bob", BOB_TOTP_SECRET, true));
    }

    /**
     * 建立一個使用者物件（密碼已雜湊）。
     *
     * @param username    帳號
     * @param totpSecret  TOTP 密鑰，未綁定傳 null
     * @param totpEnabled 是否已啟用 TOTP
     * @return 尚未儲存的使用者
     */
    private AppUser newUser(String username, String totpSecret, boolean totpEnabled) {
        return new AppUser(null, username, passwordEncoder.encode(DEMO_PASSWORD),
                totpSecret, totpEnabled, LocalDateTime.now());
    }
}
