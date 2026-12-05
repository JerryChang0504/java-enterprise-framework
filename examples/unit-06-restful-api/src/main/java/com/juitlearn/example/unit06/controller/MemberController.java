package com.juitlearn.example.unit06.controller;

import com.juitlearn.example.unit06.dto.MemberRequest;
import com.juitlearn.example.unit06.dto.MemberResponse;
import com.juitlearn.example.unit06.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 示範標準 RESTful 資源路由：
 * GET /api/members        -> 查全部
 * GET /api/members/{id}   -> 查單筆
 * POST /api/members       -> 新增
 * PUT /api/members/{id}   -> 整筆更新
 * DELETE /api/members/{id}-> 刪除
 */
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    List<MemberResponse> list() {
        return memberService.listAll().stream().map(MemberResponse::from).toList();
    }

    @GetMapping("/{id}")
    MemberResponse get(@PathVariable Long id) {
        return MemberResponse.from(memberService.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    MemberResponse create(@Valid @RequestBody MemberRequest request) {
        return MemberResponse.from(memberService.create(request.name(), request.email()));
    }

    @PutMapping("/{id}")
    MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberRequest request) {
        return MemberResponse.from(memberService.update(id, request.name(), request.email()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        memberService.delete(id);
    }
}
