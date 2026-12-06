package com.juitlearn.example.explogin.controller;

import com.juitlearn.example.explogin.service.LoginService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 登入／登出流程的控制器（Controller），示範用 {@link HttpSession} 保存登入狀態，
 * 並用 view 名稱（搭配 JSP）呈現登入、歡迎、登出頁面。
 */
@Controller
public class LoginController {

    /** 負責檢查帳號密碼是否正確的服務物件，由建構子注入。 */
    private final LoginService loginService;

    /**
     * 建構子注入：{@link LoginService} 由 Spring 容器建立並傳入，而非自行 new 出來。
     *
     * @param loginService 登入檢查服務
     */
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    /**
     * 顯示登入頁面。
     *
     * @return view 名稱，會解析成 /WEB-INF/views/login.jsp
     */
    @GetMapping("/")
    String loginPage() {
        return "login";
    }

    /**
     * 處理登入表單送出：帳密正確就把使用者名稱存進 Session 並導向歡迎頁，
     * 否則帶著錯誤訊息回到登入頁。
     *
     * @param username 使用者輸入的帳號
     * @param password 使用者輸入的密碼
     * @param session  目前的 HTTP Session，用來保存登入狀態
     * @param model    放進頁面渲染所需資料的容器（例如錯誤訊息）
     * @return 登入成功時重導向 /welcome；失敗時回到 login 頁面
     */
    @PostMapping("/login")
    String login(@RequestParam String username,
                 @RequestParam String password,
                 HttpSession session,
                 Model model) {
        if (loginService.checkLogin(username, password)) {
            session.setAttribute("username", username);
            return "redirect:/welcome";
        }
        model.addAttribute("error", "帳號或密碼錯誤");
        return "login";
    }

    /**
     * 顯示歡迎頁面；若 Session 裡沒有登入資訊，代表尚未登入，導回登入頁。
     *
     * @param session 目前的 HTTP Session
     * @param model   放進頁面渲染所需資料的容器（例如使用者名稱）
     * @return view 名稱 welcome，或在未登入時重導向 /
     */
    @GetMapping("/welcome")
    String welcome(HttpSession session, Model model) {
        Object username = session.getAttribute("username");
        if (username == null) {
            return "redirect:/";
        }
        model.addAttribute("username", username);
        return "welcome";
    }

    /**
     * 登出：清空目前的 Session 並導回登入頁。
     *
     * @param session 目前的 HTTP Session
     * @return 重導向到 /
     */
    @GetMapping("/logout")
    String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
