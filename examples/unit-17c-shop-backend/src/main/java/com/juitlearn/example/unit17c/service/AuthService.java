package com.juitlearn.example.unit17c.service;

import com.juitlearn.example.unit17c.dto.LoginRequest;
import com.juitlearn.example.unit17c.dto.LoginResponse;
import com.juitlearn.example.unit17c.dto.RegisterRequest;
import com.juitlearn.example.unit17c.dto.UserResponse;
import com.juitlearn.example.unit17c.entity.Role;
import com.juitlearn.example.unit17c.entity.ShopUser;
import com.juitlearn.example.unit17c.exception.ConflictException;
import com.juitlearn.example.unit17c.repository.ShopUserRepository;
import com.juitlearn.example.unit17c.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** 註冊與登入的業務邏輯。 */
@Service
public class AuthService {

    /** 會員資料存取。 */
    private final ShopUserRepository users;

    /** 密碼雜湊器。 */
    private final PasswordEncoder encoder;

    /** JWT 服務。 */
    private final JwtService jwtService;

    /**
     * 建立服務。
     *
     * @param users 會員資料存取
     * @param encoder 密碼雜湊器
     * @param jwtService JWT 服務
     */
    public AuthService(ShopUserRepository users, PasswordEncoder encoder, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    /**
     * 註冊（角色固定 USER，避免自行註冊成 ADMIN）。
     *
     * @param request 註冊資料
     * @throws ConflictException Email 已被註冊時
     */
    public void register(RegisterRequest request) {
        if (users.existsByEmail(request.getEmail())) {
            throw new ConflictException("此 Email 已被註冊");
        }
        users.save(new ShopUser(null, request.getEmail(), encoder.encode(request.getPassword()),
                request.getName(), Role.USER));
    }

    /**
     * 登入：比對 BCrypt 雜湊，成功就簽發 token（subject 放會員 id）。
     * Email 不存在與密碼錯誤用同一個訊息，不洩漏帳號是否存在。
     *
     * @param request Email 與密碼
     * @return token 與會員資訊
     * @throws BadCredentialsException 帳號或密碼錯誤時
     */
    public LoginResponse login(LoginRequest request) {
        ShopUser u = users.findByEmail(request.getEmail())
                .filter(x -> encoder.matches(request.getPassword(), x.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Email 或密碼錯誤"));
        String token = jwtService.generateToken(String.valueOf(u.getId()), u.getRole().name());
        return new LoginResponse(token, jwtService.getExpiresInSeconds(),
                new UserResponse(u.getId(), u.getEmail(), u.getName(), u.getRole().name()));
    }
}
