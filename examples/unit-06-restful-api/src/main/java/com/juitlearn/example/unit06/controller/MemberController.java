package com.juitlearn.example.unit06.controller;

import com.juitlearn.example.unit06.dto.MemberRequest;
import com.juitlearn.example.unit06.dto.MemberResponse;
import com.juitlearn.example.unit06.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 *
 * unit-06b-swagger 的練習案例：本 Controller 已補上完整 Swagger 註解，
 * 可對照 unit-06b-swagger 的 TaskController 一起看。
 */
@Tag(name = "Member", description = "會員管理 API —— unit-06b Swagger 練習案例")
@RestController
@RequestMapping("/api/members")
public class MemberController {

    /** 會員業務邏輯服務，實際的資料存取與規則驗證都委派給它。 */
    private final MemberService memberService;

    /**
     * 以建構子注入 {@link MemberService}。
     *
     * @param memberService 會員服務
     */
    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    /**
     * 查詢所有會員。
     *
     * @return 所有會員的回應 DTO 清單
     */
    @Operation(summary = "查詢所有會員", description = "回傳目前資料庫中的所有會員")
    @ApiResponse(responseCode = "200", description = "查詢成功")
    @GetMapping
    List<MemberResponse> list() {
        return memberService.listAll().stream().map(MemberResponse::from).toList();
    }

    /**
     * 依 id 查詢單一會員。
     *
     * @param id 會員 id
     * @return 對應的會員回應 DTO
     */
    @Operation(summary = "查詢單一會員", description = "依 id 查詢，查不到會回傳 404")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查詢成功"),
            @ApiResponse(responseCode = "404", description = "找不到對應 id 的會員")
    })
    @GetMapping("/{id}")
    MemberResponse get(
            @Parameter(description = "會員 id", example = "1") @PathVariable Long id) {
        return MemberResponse.from(memberService.get(id));
    }

    /**
     * 新增一筆會員資料。
     *
     * @param request 建立會員所需的欄位（name／email）
     * @return 建立成功後的會員回應 DTO（含伺服器產生的 id）
     */
    @Operation(summary = "新增會員", description = "name／email 皆為必填，email 需符合 Email 格式")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "新增成功，回傳建立好的會員（含伺服器產生的 id）"),
            @ApiResponse(responseCode = "400", description = "請求格式錯誤，例如 email 格式不正確或欄位為空")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    MemberResponse create(@Valid @RequestBody MemberRequest request) {
        return MemberResponse.from(memberService.create(request.name(), request.email()));
    }

    /**
     * 整筆覆蓋更新指定 id 的會員資料。
     *
     * @param id      要更新的會員 id
     * @param request 新的 name／email 欄位
     * @return 更新後的會員回應 DTO
     */
    @Operation(summary = "更新會員", description = "整筆覆蓋 name／email，查不到會回傳 404")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "400", description = "請求格式錯誤"),
            @ApiResponse(responseCode = "404", description = "找不到對應 id 的會員")
    })
    @PutMapping("/{id}")
    MemberResponse update(
            @Parameter(description = "會員 id", example = "1") @PathVariable Long id,
            @Valid @RequestBody MemberRequest request) {
        return MemberResponse.from(memberService.update(id, request.name(), request.email()));
    }

    /**
     * 依 id 刪除會員。
     *
     * @param id 要刪除的會員 id
     */
    @Operation(summary = "刪除會員", description = "依 id 刪除，查不到會回傳 404")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "刪除成功，無回應內容"),
            @ApiResponse(responseCode = "404", description = "找不到對應 id 的會員")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(
            @Parameter(description = "會員 id", example = "1") @PathVariable Long id) {
        memberService.delete(id);
    }
}
