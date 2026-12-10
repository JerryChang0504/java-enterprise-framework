package com.juitlearn.example.totp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.util.Utils;

/**
 * TOTP（Time-based One-Time Password，RFC 6238）核心服務：產生密鑰、產生綁定用 QR Code、驗證動態碼。
 *
 * <p>演算法參數採 Google Authenticator 相容的預設值：HMAC-SHA1、6 位數、每 30 秒換一組。</p>
 */
@Service
public class TotpService {

    /** 動態碼位數 */
    private static final int DIGITS = 6;

    /** 動態碼有效區間（秒） */
    private static final int PERIOD_SECONDS = 30;

    /** 在 Authenticator 顯示的發行者名稱 */
    private final String issuer;

    /** 密鑰產生器（預設產生 32 字元的 Base32 隨機字串） */
    private final SecretGenerator secretGenerator = new DefaultSecretGenerator();

    /** QR Code 產生器 */
    private final QrGenerator qrGenerator = new ZxingPngQrGenerator();

    /** 動態碼驗證器 */
    private final CodeVerifier codeVerifier;

    /**
     * 建構子：讀取設定並組出驗證器。
     *
     * @param issuer             發行者名稱（app.totp.issuer）
     * @param allowedDiscrepancy 容許的時間誤差，單位為 30 秒區間（app.totp.allowed-discrepancy）
     */
    public TotpService(@Value("${app.totp.issuer}") String issuer,
                       @Value("${app.totp.allowed-discrepancy}") int allowedDiscrepancy) {
        this.issuer = issuer;
        CodeGenerator codeGenerator = new DefaultCodeGenerator(HashingAlgorithm.SHA1, DIGITS);
        DefaultCodeVerifier verifier = new DefaultCodeVerifier(codeGenerator, new SystemTimeProvider());
        verifier.setTimePeriod(PERIOD_SECONDS);
        verifier.setAllowedTimePeriodDiscrepancy(allowedDiscrepancy);
        this.codeVerifier = verifier;
    }

    /**
     * 產生一把新的 TOTP 共享密鑰。
     *
     * @return Base32 編碼的隨機密鑰
     */
    public String generateSecret() {
        return secretGenerator.generate();
    }

    /**
     * 產生綁定用的 QR Code（內容是 otpauth:// URI），以 data URI 形式回傳，可直接放進 img 的 src。
     *
     * @param username 帳號（顯示在 Authenticator 裡）
     * @param secret   TOTP 共享密鑰
     * @return PNG 圖片的 data URI
     * @throws IllegalStateException 產生 QR Code 失敗時拋出
     */
    public String qrCodeDataUri(String username, String secret) {
        QrData data = new QrData.Builder()
                .label(username)
                .secret(secret)
                .issuer(issuer)
                .algorithm(HashingAlgorithm.SHA1)
                .digits(DIGITS)
                .period(PERIOD_SECONDS)
                .build();
        try {
            return Utils.getDataUriForImage(qrGenerator.generate(data), qrGenerator.getImageMimeType());
        } catch (QrGenerationException e) {
            throw new IllegalStateException("產生 QR Code 失敗", e);
        }
    }

    /**
     * 驗證使用者輸入的動態碼。格式不是 6 位數字直接視為錯誤。
     *
     * @param secret TOTP 共享密鑰
     * @param code   使用者輸入的動態碼
     * @return 動態碼在容許的時間範圍內有效則為 true
     */
    public boolean verify(String secret, String code) {
        return secret != null && code != null && code.matches("\\d{" + DIGITS + "}")
                && codeVerifier.isValidCode(secret, code);
    }
}
