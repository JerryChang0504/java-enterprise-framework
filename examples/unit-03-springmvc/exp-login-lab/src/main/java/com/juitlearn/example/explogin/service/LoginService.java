package com.juitlearn.example.explogin.service;

import org.springframework.stereotype.Service;

/**
 * 示範用的登入檢查：帳密寫死在程式裡，正式環境必須改成查資料庫 + 雜湊比對密碼。
 */
@Service
public class LoginService {

    /**
     * 檢查帳號密碼是否正確（示範用，寫死比對值）。
     *
     * @param username 使用者輸入的帳號
     * @param password 使用者輸入的密碼
     * @return 帳密都正確時回傳 true，否則回傳 false
     */
    public boolean checkLogin(String username, String password) {
        return "aaa".equals(username) && "111".equals(password);
    }
}
