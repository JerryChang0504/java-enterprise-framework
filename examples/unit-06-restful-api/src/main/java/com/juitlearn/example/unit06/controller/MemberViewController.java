package com.juitlearn.example.unit06.controller;

import com.juitlearn.example.unit06.service.MemberService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 瀏覽器可直接操作的 JSP 畫面，跟 {@link MemberController}（REST API，
 * 路徑 /api/members，給 unit-17 的 React 範例串接用）並存，共用同一個
 * MemberService，差別只在這裡回傳 JSP 畫面而不是 JSON。
 */
@Controller
public class MemberViewController {

    /** 會員業務邏輯服務，與 {@link MemberController} 共用同一份實例。 */
    private final MemberService memberService;

    /**
     * 以建構子注入 {@link MemberService}。
     *
     * @param memberService 會員服務
     */
    public MemberViewController(MemberService memberService) {
        this.memberService = memberService;
    }

    /**
     * 顯示會員列表畫面。
     *
     * @param model 用來把資料傳給 JSP 的 Model
     * @return 視圖名稱 memberList（對應 memberList.jsp）
     */
    @GetMapping("/web/members")
    String list(Model model) {
        model.addAttribute("members", memberService.listAll());
        return "memberList";
    }

    /**
     * 顯示新增會員的表單畫面。
     *
     * @return 視圖名稱 memberForm（對應 memberForm.jsp）
     */
    @GetMapping("/web/members/new")
    String newForm() {
        return "memberForm";
    }

    /**
     * 處理表單送出的新增會員請求，完成後導回列表頁（Post/Redirect/Get）。
     *
     * @param name  表單輸入的會員姓名
     * @param email 表單輸入的會員 Email
     * @return 重新導向到會員列表頁
     */
    @PostMapping("/web/members")
    String create(@RequestParam String name, @RequestParam String email) {
        memberService.create(name, email);
        return "redirect:/web/members";
    }

    /**
     * 刪除指定 id 的會員，完成後導回列表頁。
     *
     * @param id 要刪除的會員 id
     * @return 重新導向到會員列表頁
     */
    @PostMapping("/web/members/{id}/delete")
    String delete(@PathVariable Long id) {
        memberService.delete(id);
        return "redirect:/web/members";
    }
}
