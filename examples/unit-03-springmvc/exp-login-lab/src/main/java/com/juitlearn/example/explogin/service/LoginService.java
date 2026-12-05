package com.juitlearn.example.explogin.service;

import org.springframework.stereotype.Service;

/**
 * 示範用的登入檢查：帳密寫死在程式裡，正式環境必須改成查資料庫 + 雜湊比對密碼。
 */
@Service
public class LoginService {

    public boolean checkLogin(String username, String password) {
        return "aaa".equals(username) && "111".equals(password);
    }
}
