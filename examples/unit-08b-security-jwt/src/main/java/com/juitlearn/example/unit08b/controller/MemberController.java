package com.juitlearn.example.unit08b.controller;

import com.juitlearn.example.unit08b.dto.MemberRequest;
import com.juitlearn.example.unit08b.entity.Member;
import com.juitlearn.example.unit08b.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 受保護的會員 API：登入即可查詢；新增與刪除限 ADMIN（規則在 SecurityConfig）。 */
@RestController
@RequestMapping("/api/members")
@Tag(name = "Member", description = "會員（需要登入）")
public class MemberController {

    /** 會員業務邏輯。 */
    private final MemberService service;

    /**
     * 建立 Controller。
     *
     * @param service 會員服務
     */
    public MemberController(MemberService service) {
        this.service = service;
    }

    /**
     * 查全部會員（USER、ADMIN 都可以）。
     *
     * @return 會員清單
     */
    @GetMapping
    @Operation(summary = "查詢全部會員")
    public List<Member> list() {
        return service.findAll();
    }

    /**
     * 依關鍵字搜尋會員（USER、ADMIN 都可以）。
     *
     * @param keyword 搜尋關鍵字
     * @return 符合的會員
     */
    @GetMapping("/search")
    @Operation(summary = "依關鍵字搜尋會員")
    public List<Member> search(@RequestParam String keyword) {
        return service.search(keyword);
    }

    /**
     * 新增會員（僅 ADMIN）。
     *
     * @param request 會員資料
     * @return 已儲存的會員
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "新增會員（僅 ADMIN）")
    public Member create(@Valid @RequestBody MemberRequest request) {
        return service.create(request);
    }

    /**
     * 刪除會員（僅 ADMIN）。
     *
     * @param id 會員主鍵
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "刪除會員（僅 ADMIN）")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
