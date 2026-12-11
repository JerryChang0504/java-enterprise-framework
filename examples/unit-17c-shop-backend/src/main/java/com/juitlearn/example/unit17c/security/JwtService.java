package com.juitlearn.example.unit17c.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** 簽發與驗證 JWT。token 內放使用者帳號（subject）與角色（role），並設定到期時間。 */
@Service
public class JwtService {

    /** 簽章用的金鑰（由 secret 字串產生）。 */
    private final SecretKey key;

    /** token 有效時間。 */
    private final Duration expiration;

    /**
     * 建立服務。
     *
     * @param secret 簽章 secret，至少 32 個字元（來自環境變數 JWT_SECRET）
     * @param expirationMinutes token 有效分鐘數
     */
    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = Duration.ofMinutes(expirationMinutes);
    }

    /**
     * 簽發 token。
     *
     * @param username 登入帳號
     * @param role 角色名稱
     * @return JWT 字串
     */
    public String generateToken(String username, String role) {
        return generateToken(username, role, Instant.now(), expiration);
    }

    /**
     * 簽發 token（可指定發行時間與有效時間，測試「過期」時使用）。
     *
     * @param username 登入帳號
     * @param role 角色名稱
     * @param issuedAt 發行時間
     * @param validFor 有效時間
     * @return JWT 字串
     */
    public String generateToken(String username, String role, Instant issuedAt, Duration validFor) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(issuedAt.plus(validFor)))
                .signWith(key)
                .compact();
    }

    /**
     * 驗證 token 並取出內容；簽章錯誤、被竄改或過期都會丟出例外。
     *
     * @param token JWT 字串
     * @return token 內的 claims
     * @throws JwtException token 無效時
     */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    /**
     * 取得 token 有效秒數。
     *
     * @return 有效秒數
     */
    public long getExpiresInSeconds() {
        return expiration.toSeconds();
    }
}
