package com.juitlearn.capstone;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.juitlearn.capstone.dto.LoginRequest;
import com.juitlearn.capstone.repository.ShopUserRepository;
import com.juitlearn.capstone.security.JwtService;
import com.juitlearn.capstone.service.LoginLogService;
import com.juitlearn.capstone.service.AuthService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

/** AuthService 的單元測試：驗證帳號不存在時也會做一次密碼比對（防計時攻擊）。 */
class AuthServiceTest {

    /** 帳號不存在：回「Email 或密碼錯誤」，而且照樣呼叫 BCrypt 比對一次（建構時另有一次 encode）。 */
    @Test
    void unknownEmailStillRunsPasswordCheck() {
        ShopUserRepository users = mock(ShopUserRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(encoder.encode(anyString())).thenReturn("dummy-hash");
        when(users.findByEmail("nobody@demo.com")).thenReturn(Optional.empty());
        AuthService service = new AuthService(users, encoder, mock(JwtService.class), mock(LoginLogService.class));

        LoginRequest request = new LoginRequest();
        request.setEmail("Nobody@Demo.com");
        request.setPassword("whatever1");

        assertThatThrownBy(() -> service.login(request, "127.0.0.1"))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Email 或密碼錯誤");
        verify(encoder, times(1)).matches("whatever1", "dummy-hash");
    }
}
