package com.juitlearn.capstone;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.juitlearn.capstone.entity.PasswordResetToken;
import com.juitlearn.capstone.entity.Role;
import com.juitlearn.capstone.entity.ShopUser;
import com.juitlearn.capstone.exception.InvalidResetTokenException;
import com.juitlearn.capstone.repository.PasswordResetTokenRepository;
import com.juitlearn.capstone.repository.ShopUserRepository;
import com.juitlearn.capstone.service.PasswordResetService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

/** PasswordResetService 的單元測試：過期的 token 不能用，而且不會動到密碼。 */
class PasswordResetServiceTest {

    /** token 已過期：丟 InvalidResetTokenException，不改密碼。 */
    @Test
    void expiredTokenIsRejectedAndPasswordUntouched() {
        ShopUserRepository users = mock(ShopUserRepository.class);
        PasswordResetTokenRepository tokens = mock(PasswordResetTokenRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        ShopUser user = new ShopUser(1L, "a@demo.com", "old-hash", "A", Role.USER);
        PasswordResetToken expired = new PasswordResetToken(1L, user, "hash",
                LocalDateTime.now().minusMinutes(1), LocalDateTime.now().minusMinutes(16));
        when(tokens.findByTokenHash(anyString())).thenReturn(Optional.of(expired));
        PasswordResetService service = new PasswordResetService(users, tokens, encoder, "http://localhost:5173", 15);

        assertThatThrownBy(() -> service.resetPassword("any-token", "newpass1"))
                .isInstanceOf(InvalidResetTokenException.class);
        verify(users, never()).save(user);
        verify(encoder, never()).encode(anyString());
    }
}
