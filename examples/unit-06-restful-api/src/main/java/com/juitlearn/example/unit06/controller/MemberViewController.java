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

    private final MemberService memberService;

    public MemberViewController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/web/members")
    String list(Model model) {
        model.addAttribute("members", memberService.listAll());
        return "memberList";
    }

    @GetMapping("/web/members/new")
    String newForm() {
        return "memberForm";
    }

    @PostMapping("/web/members")
    String create(@RequestParam String name, @RequestParam String email) {
        memberService.create(name, email);
        return "redirect:/web/members";
    }

    @PostMapping("/web/members/{id}/delete")
    String delete(@PathVariable Long id) {
        memberService.delete(id);
        return "redirect:/web/members";
    }
}
