package com.juitlearn.example.unit06b.controller;

import com.juitlearn.example.unit06b.dto.TaskRequest;
import com.juitlearn.example.unit06b.dto.TaskResponse;
import com.juitlearn.example.unit06b.service.TaskService;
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
 * 本單元的練習重點：每個端點、每個 DTO 欄位都示範一次常用的 Swagger／OpenAPI
 * 註解，讓學員在同一支 Controller 裡看到完整的註解詞彙。
 * 實際瀏覽：http://localhost:8080/swagger-ui.html
 */
@Tag(name = "Task", description = "待辦事項管理 API —— 本單元 Swagger 註解練習的主角")
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    /** 待辦事項業務邏輯服務（記憶體儲存，見 {@link com.juitlearn.example.unit06b.store.TaskStore}）。 */
    private final TaskService taskService;

    /**
     * 以建構子注入 {@link TaskService}。
     *
     * @param taskService 待辦事項服務
     */
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * 查詢所有待辦事項。
     *
     * @return 所有待辦事項的回應 DTO 清單
     */
    @Operation(summary = "查詢所有待辦事項", description = "依建立順序回傳目前記憶體中的所有待辦事項")
    @ApiResponse(responseCode = "200", description = "查詢成功")
    @GetMapping
    public List<TaskResponse> list() {
        return taskService.listAll().stream().map(TaskResponse::from).toList();
    }

    /**
     * 依 id 查詢單一待辦事項。
     *
     * @param id 待辦事項流水號
     * @return 對應的待辦事項回應 DTO
     */
    @Operation(summary = "查詢單筆待辦事項", description = "依 id 查詢，查不到會回傳 404")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查詢成功"),
            @ApiResponse(responseCode = "404", description = "找不到對應 id 的待辦事項")
    })
    @GetMapping("/{id}")
    public TaskResponse get(
            @Parameter(description = "待辦事項流水號", example = "1") @PathVariable Long id) {
        return TaskResponse.from(taskService.get(id));
    }

    /**
     * 新增一筆待辦事項。
     *
     * @param request 建立待辦事項所需的欄位（title／done）
     * @return 建立成功後的待辦事項回應 DTO（含伺服器產生的 id）
     */
    @Operation(summary = "新增待辦事項", description = "title 不可為空白，done 預設為 false")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "新增成功，回傳建立好的待辦事項（含伺服器產生的 id）"),
            @ApiResponse(responseCode = "400", description = "請求格式錯誤，例如 title 為空白")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody TaskRequest request) {
        return TaskResponse.from(taskService.create(request.title(), request.done()));
    }

    /**
     * 整筆覆蓋更新指定 id 的待辦事項。
     *
     * @param id      要更新的待辦事項流水號
     * @param request 新的 title／done 欄位
     * @return 更新後的待辦事項回應 DTO
     */
    @Operation(summary = "更新待辦事項", description = "整筆覆蓋 title／done，查不到會回傳 404")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "404", description = "找不到對應 id 的待辦事項")
    })
    @PutMapping("/{id}")
    public TaskResponse update(
            @Parameter(description = "待辦事項流水號", example = "1") @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        return TaskResponse.from(taskService.update(id, request.title(), request.done()));
    }

    /**
     * 依 id 刪除待辦事項。
     *
     * @param id 要刪除的待辦事項流水號
     */
    @Operation(summary = "刪除待辦事項", description = "依 id 刪除，查不到會回傳 404")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "刪除成功，無回應內容"),
            @ApiResponse(responseCode = "404", description = "找不到對應 id 的待辦事項")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "待辦事項流水號", example = "1") @PathVariable Long id) {
        taskService.delete(id);
    }
}
