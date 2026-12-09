package com.juitlearn.example.googlelogin.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import com.juitlearn.example.googlelogin.entity.AppUser;

/**
 * 自訂 OIDC 使用者服務：Spring Security 完成 Google 驗證、取得使用者資訊後會呼叫這裡。
 *
 * <p>我們在這裡把 Google 使用者「綁定」到本地資料庫（建立或更新 app_user、寫入 login_log），
 * 並依本地角色加上 {@code ROLE_ADMIN} 或 {@code ROLE_USER} 權限，後續的 hasRole 授權就靠它。</p>
 */
@Service
public class GoogleOidcUserService extends OidcUserService {

    /** 使用者業務邏輯 */
    private final AppUserService appUserService;

    /**
     * 建構子注入。
     *
     * @param appUserService 使用者業務邏輯
     */
    public GoogleOidcUserService(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    /**
     * 載入 Google 使用者並同步到本地資料庫。
     *
     * @param userRequest 包含 ID Token 與 Access Token 的請求
     * @return 附帶本地角色權限的 OidcUser
     * @throws OAuth2AuthenticationException 向 Google 取得使用者資訊失敗時拋出
     */
    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        AppUser user = appUserService.recordLogin(
                oidcUser.getSubject(), oidcUser.getEmail(), oidcUser.getFullName(), oidcUser.getPicture());

        Set<GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
        return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo());
    }
}
