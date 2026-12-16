package com.juitlearn.capstone.service;

import com.juitlearn.capstone.entity.PasswordResetToken;
import com.juitlearn.capstone.entity.ShopUser;
import com.juitlearn.capstone.exception.InvalidResetTokenException;
import com.juitlearn.capstone.repository.PasswordResetTokenRepository;
import com.juitlearn.capstone.repository.ShopUserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 忘記密碼：申請重設、用 token 設定新密碼。
 * 教學版不寄信：重設連結只會<strong>印在後端 log</strong>，真實系統要改成寄 Email，且連結絕對不能出現在 API 回應或 log 裡。
 */
@Service
public class PasswordResetService {

    /** 日誌。 */
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);

    /** 產生不可預測 token 的亂數來源。 */
    private final SecureRandom random = new SecureRandom();

    /** 會員資料存取。 */
    private final ShopUserRepository users;

    /** 重設 token 資料存取。 */
    private final PasswordResetTokenRepository tokens;

    /** 密碼雜湊器。 */
    private final PasswordEncoder encoder;

    /** 前端網址，用來組出重設連結。 */
    private final String frontendUrl;

    /** token 有效分鐘數。 */
    private final long expirationMinutes;

    /**
     * 建立服務。
     *
     * @param users 會員資料存取
     * @param tokens 重設 token 資料存取
     * @param encoder 密碼雜湊器
     * @param frontendUrl 前端網址（組重設連結用）
     * @param expirationMinutes token 有效分鐘數
     */
    public PasswordResetService(ShopUserRepository users, PasswordResetTokenRepository tokens,
            PasswordEncoder encoder, @Value("${app.frontend-url}") String frontendUrl,
            @Value("${app.password-reset.expiration-minutes}") long expirationMinutes) {
        this.users = users;
        this.tokens = tokens;
        this.encoder = encoder;
        this.frontendUrl = frontendUrl.replaceAll("/+$", "");
        this.expirationMinutes = expirationMinutes;
    }

    /**
     * 申請重設密碼。Email 有註冊時才產生 token 並把重設連結印到 log；沒註冊時什麼都不做。
     * 呼叫端不論結果都回同一句話，避免被拿來試探某個 Email 有沒有註冊。
     * 同一會員再次申請時，先前的連結會失效。
     *
     * @param email 使用者輸入的 Email
     */
    @Transactional
    public void requestReset(String email) {
        Optional<ShopUser> found = users.findByEmail(email.trim().toLowerCase(Locale.ROOT));
        if (found.isEmpty()) {
            log.info("忘記密碼：Email 未註冊，不產生連結");
            return;
        }
        ShopUser user = found.get();
        tokens.deleteByUserId(user.getId());
        String raw = newToken();
        LocalDateTime now = LocalDateTime.now();
        tokens.save(new PasswordResetToken(null, user, sha256(raw), now.plusMinutes(expirationMinutes), now));
        // 教學版：用 log 代替寄信。正式系統請寄 Email，並且不要把連結寫進 log。
        log.info("【教學版】{} 的密碼重設連結（{} 分鐘內有效）：{}/reset-password?token={}",
                user.getEmail(), expirationMinutes, frontendUrl, raw);
    }

    /**
     * 用 token 設定新密碼；成功後這個會員的所有重設連結都失效。
     *
     * @param token 重設連結裡的 token 原文
     * @param newPassword 新密碼（明碼，只在這裡雜湊後儲存）
     * @throws InvalidResetTokenException token 不存在、已使用或已過期時
     */
    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken t = tokens.findByTokenHash(sha256(token))
                .filter(x -> x.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new InvalidResetTokenException("重設連結無效或已過期，請重新申請"));
        ShopUser user = t.getUser();
        user.setPasswordHash(encoder.encode(newPassword));
        users.save(user);
        tokens.deleteByUserId(user.getId());
    }

    /**
     * 產生 32 位元組的隨機 token（URL 安全的 Base64）。
     *
     * @return token 原文
     */
    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * 計算 SHA-256（十六進位）。資料庫只存雜湊，不存 token 原文。
     *
     * @param value 原文
     * @return 64 字元十六進位雜湊
     */
    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
