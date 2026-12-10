package com.juitlearn.example.totp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.exceptions.CodeGenerationException;

/**
 * {@link TotpService} 的單元測試：不啟動 Spring、不連資料庫，只驗證 TOTP 本身的行為。
 */
class TotpServiceTest {

    /** 測試用密鑰（Base32） */
    private static final String SECRET = "JBSWY3DPEHPK3PXP";

    /** 每個區間 30 秒，容許前後各 1 個區間 */
    private final TotpService service = new TotpService("Test", 1);

    /**
     * 以 TOTP 的定義算出指定時間區間的正確動態碼：counter = 現在時間（秒）÷ 30。
     *
     * @param offsetSteps 相對於目前區間的偏移（0 = 目前，-1 = 上一個 30 秒）
     * @return 6 位數動態碼
     * @throws CodeGenerationException 產生失敗時拋出
     */
    private String codeAt(int offsetSteps) throws CodeGenerationException {
        long counter = Math.floorDiv(System.currentTimeMillis() / 1000, 30) + offsetSteps;
        return new DefaultCodeGenerator(HashingAlgorithm.SHA1, 6).generate(SECRET, counter);
    }

    /**
     * 目前區間的動態碼應驗證通過。
     *
     * @throws Exception 產生動態碼失敗時拋出
     */
    @Test
    void currentCodeIsAccepted() throws Exception {
        assertTrue(service.verify(SECRET, codeAt(0)));
    }

    /**
     * 上一個區間的碼在容許誤差（±1）內仍應通過，用來吸收時鐘差。
     *
     * @throws Exception 產生動態碼失敗時拋出
     */
    @Test
    void previousStepWithinDiscrepancyIsAccepted() throws Exception {
        assertTrue(service.verify(SECRET, codeAt(-1)));
    }

    /**
     * 超出容許誤差（落後 3 個區間 = 90 秒）的舊碼應被拒絕。
     *
     * @throws Exception 產生動態碼失敗時拋出
     */
    @Test
    void staleCodeIsRejected() throws Exception {
        assertFalse(service.verify(SECRET, codeAt(-3)));
    }

    /**
     * 格式不是 6 位數字、或缺少密鑰時應直接拒絕。
     */
    @Test
    void malformedInputIsRejected() {
        assertFalse(service.verify(SECRET, "12345"));
        assertFalse(service.verify(SECRET, "abcdef"));
        assertFalse(service.verify(SECRET, null));
        assertFalse(service.verify(null, "123456"));
    }

    /**
     * 產生的密鑰為 32 字元 Base32，QR Code 為 PNG data URI。
     */
    @Test
    void secretAndQrCodeAreGenerated() {
        String secret = service.generateSecret();
        assertEquals(32, secret.length());
        assertTrue(service.qrCodeDataUri("alice", secret).startsWith("data:image/png;base64,"));
    }
}
