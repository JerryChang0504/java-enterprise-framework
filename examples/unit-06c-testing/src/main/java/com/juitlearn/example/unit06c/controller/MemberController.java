package com.juitlearn.example.unit06c.controller;

import com.juitlearn.example.unit06c.dto.MemberRequest;
import com.juitlearn.example.unit06c.entity.Member;
import com.juitlearn.example.unit06c.service.MemberService;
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

/** 會員 REST API：負責 HTTP 與 JSON，邏輯交給 Service（用 MockMvc 測這一層）。 */
@RestController
@RequestMapping("/api/members")
@Tag(name = "Member", description = "會員")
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
     * 查單一會員。
     *
     * @param id 會員主鍵
     * @return 會員
     */
    @GetMapping("/{id}")
    @Operation(summary = "查詢單一會員")
    public Member get(@PathVariable Long id) {
        return service.getById(id);
    }

    /**
     * 依關鍵字搜尋會員。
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
     * 新增會員。
     *
     * @param request 會員資料
     * @return 已儲存的會員
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "新增會員")
    public Member create(@Valid @RequestBody MemberRequest request) {
        return service.create(request);
    }

    /**
     * 刪除會員。
     *
     * @param id 會員主鍵
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "刪除會員")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
