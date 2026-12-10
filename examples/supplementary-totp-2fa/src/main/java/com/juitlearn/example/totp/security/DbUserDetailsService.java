package com.juitlearn.example.totp.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.juitlearn.example.totp.repository.AppUserRepository;

/**
 * 從資料庫載入使用者供 Spring Security 做帳號密碼驗證（比對的是 BCrypt 雜湊）。
 */
@Service
public class DbUserDetailsService implements UserDetailsService {

    /** 使用者資料存取 */
    private final AppUserRepository userRepository;

    /**
     * 建構子注入。
     *
     * @param userRepository 使用者資料存取
     */
    public DbUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 依帳號載入使用者。
     *
     * @param username 登入帳號
     * @return Spring Security 的使用者資料（含密碼雜湊與角色）
     * @throws UsernameNotFoundException 查無此帳號時拋出
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .map(u -> User.withUsername(u.getUsername()).password(u.getPasswordHash()).roles("USER").build())
                .orElseThrow(() -> new UsernameNotFoundException("查無使用者：" + username));
    }
}
