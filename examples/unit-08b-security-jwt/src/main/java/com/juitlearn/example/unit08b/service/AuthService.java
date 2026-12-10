package com.juitlearn.example.unit08b.service;

import com.juitlearn.example.unit08b.dto.LoginResponse;
import com.juitlearn.example.unit08b.dto.RegisterRequest;
import com.juitlearn.example.unit08b.entity.AppUser;
import com.juitlearn.example.unit08b.entity.Role;
import com.juitlearn.example.unit08b.exception.ConflictException;
import com.juitlearn.example.unit08b.repository.AppUserRepository;
import com.juitlearn.example.unit08b.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** 註冊與登入的業務邏輯。 */
@Service
public class AuthService {

    /** 使用者資料存取。 */
    private final AppUserRepository users;

    /** 密碼雜湊器。 */
    private final PasswordEncoder encoder;

    /** JWT 服務。 */
    private final JwtService jwtService;

    /**
     * 建立服務。
     *
     * @param users 使用者資料存取
     * @param encoder 密碼雜湊器
     * @param jwtService JWT 服務
     */
    public AuthService(AppUserRepository users, PasswordEncoder encoder, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    /**
     * 註冊新使用者（角色固定為 USER，避免有人自己註冊成 ADMIN）。
     *
     * @param request 帳號與密碼
     * @throws ConflictException 帳號已存在時
     */
    public void register(RegisterRequest request) {
        if (users.existsByUsername(request.getUsername())) {
            throw new ConflictException("帳號已存在");
        }
        users.save(new AppUser(null, request.getUsername(), encoder.encode(request.getPassword()), Role.USER));
    }

    /**
     * 登入：比對 BCrypt 雜湊，成功就簽發 token。帳號不存在與密碼錯誤用同一個訊息，不洩漏帳號是否存在。
     *
     * @param request 帳號與密碼
     * @return token 與使用者資訊
     * @throws BadCredentialsException 帳號或密碼錯誤時
     */
    public LoginResponse login(RegisterRequest request) {
        AppUser user = users.findByUsername(request.getUsername())
                .filter(u -> encoder.matches(request.getPassword(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("帳號或密碼錯誤"));
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, jwtService.getExpiresInSeconds(), user.getUsername(), user.getRole().name());
    }
}
