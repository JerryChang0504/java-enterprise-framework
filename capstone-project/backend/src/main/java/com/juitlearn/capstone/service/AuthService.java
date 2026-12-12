package com.juitlearn.capstone.service;

import com.juitlearn.capstone.dto.LoginRequest;
import com.juitlearn.capstone.dto.LoginResponse;
import com.juitlearn.capstone.dto.RegisterRequest;
import com.juitlearn.capstone.dto.UserResponse;
import com.juitlearn.capstone.entity.Role;
import com.juitlearn.capstone.entity.ShopUser;
import com.juitlearn.capstone.exception.ConflictException;
import com.juitlearn.capstone.repository.ShopUserRepository;
import com.juitlearn.capstone.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

/** 註冊與登入的業務邏輯。 */
@Service
public class AuthService {

    /** 會員資料存取。 */
    private final ShopUserRepository users;

    /** 密碼雜湊器。 */
    private final PasswordEncoder encoder;

    /** JWT 服務。 */
    private final JwtService jwtService;

    /** 登入紀錄服務。 */
    private final LoginLogService loginLogs;

    /** 假的密碼雜湊：Email 不存在時也照樣做一次 BCrypt 比對，讓回應時間與「密碼錯誤」相近。 */
    private final String dummyHash;

    /**
     * 建立服務。
     *
     * @param users 會員資料存取
     * @param encoder 密碼雜湊器
     * @param jwtService JWT 服務
     * @param loginLogs 登入紀錄服務
     */
    public AuthService(ShopUserRepository users, PasswordEncoder encoder, JwtService jwtService,
            LoginLogService loginLogs) {
        this.loginLogs = loginLogs;
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.dummyHash = encoder.encode("dummy-password-for-timing");
    }

    /**
     * 註冊（角色固定 USER，避免自行註冊成 ADMIN）。
     *
     * @param request 註冊資料
     * @throws ConflictException Email 已被註冊時
     */
    public void register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (users.existsByEmail(email)) {
            throw new ConflictException("此 Email 已被註冊");
        }
        users.save(new ShopUser(null, email, encoder.encode(request.getPassword()),
                request.getName(), Role.USER));
    }

    /**
     * 登入：比對 BCrypt 雜湊，成功就簽發 token（subject 放會員 id）。
     * Email 不存在與密碼錯誤用同一個訊息；帳號不存在時也會做一次假的 BCrypt 比對，讓回應時間與密碼錯誤相近（防止用計時推測 Email 是否註冊）。
     *
     * 不論成功或失敗都會寫一筆登入紀錄（失敗時記原因，但回給使用者的訊息仍是同一個）。
     *
     * @param request Email 與密碼
     * @param ip 來源 IP（寫入登入紀錄）
     * @return token 與會員資訊
     * @throws BadCredentialsException 帳號或密碼錯誤時
     */
    public LoginResponse login(LoginRequest request, String ip) {
        String email = normalizeEmail(request.getEmail());
        Optional<ShopUser> found = users.findByEmail(email);
        // 不論帳號是否存在，都做一次 BCrypt 比對（慢雜湊），避免從回應時間推測 Email 是否已註冊
        boolean passwordOk = encoder.matches(request.getPassword(),
                found.map(ShopUser::getPasswordHash).orElse(dummyHash));
        if (found.isEmpty() || !passwordOk) {
            loginLogs.record(email, false, found.isEmpty() ? "UNKNOWN_EMAIL" : "BAD_PASSWORD", ip);
            throw new BadCredentialsException("Email 或密碼錯誤");
        }
        ShopUser u = found.get();
        loginLogs.record(email, true, null, ip);
        String token = jwtService.generateToken(String.valueOf(u.getId()), u.getRole().name());
        return new LoginResponse(token, jwtService.getExpiresInSeconds(),
                new UserResponse(u.getId(), u.getEmail(), u.getName(), u.getRole().name()));
    }

    /**
     * Email 一律去除前後空白並轉小寫再存取，避免只有大小寫不同的帳號重複註冊。
     *
     * @param email 使用者輸入的 Email
     * @return 正規化後的 Email
     */
    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
