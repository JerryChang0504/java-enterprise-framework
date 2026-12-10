package com.juitlearn.example.unit08b;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.jsonwebtoken.JwtException;
import com.juitlearn.example.unit08b.security.JwtService;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** JwtService 的單元測試：不啟動 Spring，只驗證 token 的簽發與驗證規則。 */
class JwtServiceTest {

    /** 測試用 secret（至少 32 字元）。 */
    private static final String SECRET = "test-secret-test-secret-test-secret-1234";

    /** 受測物件。 */
    private final JwtService jwtService = new JwtService(SECRET, 60);

    /** 簽發後再解析，帳號與角色要原樣取回。 */
    @Test
    void tokenRoundTripKeepsUsernameAndRole() {
        String token = jwtService.generateToken("alice", "ADMIN");

        var claims = jwtService.parse(token);

        assertThat(claims.getSubject()).isEqualTo("alice");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
    }

    /** 已過期的 token 驗證時要丟出例外。 */
    @Test
    void expiredTokenIsRejected() {
        String token = jwtService.generateToken("alice", "USER",
                Instant.now().minus(Duration.ofHours(2)), Duration.ofHours(1));

        assertThatThrownBy(() -> jwtService.parse(token)).isInstanceOf(JwtException.class);
    }

    /** 被改過內容的 token（簽章對不上）要被拒絕。 */
    @Test
    void tamperedTokenIsRejected() {
        String token = jwtService.generateToken("alice", "USER");
        String[] parts = token.split("\\.");
        // 把 payload 換成另一個人的 payload，簽章不變
        String forgedPayload = jwtService.generateToken("alice", "ADMIN").split("\\.")[1];
        String forged = parts[0] + "." + forgedPayload + "." + parts[2];

        assertThatThrownBy(() -> jwtService.parse(forged)).isInstanceOf(JwtException.class);
    }

    /** 用另一把 secret 簽的 token 不能被接受。 */
    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        JwtService other = new JwtService("another-secret-another-secret-another-9999", 60);

        String token = other.generateToken("alice", "ADMIN");

        assertThatThrownBy(() -> jwtService.parse(token)).isInstanceOf(JwtException.class);
    }
}
