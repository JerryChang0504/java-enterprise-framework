package com.juitlearn.example.unit09.controller;

import com.juitlearn.example.unit09.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 報表產生的 REST API，實際邏輯委派給 {@link ReportService}，方便 AOP 切面攔截計時。 */
@Tag(name = "Report", description = "報表產生 API（搭配 @Around 切面示範記錄執行時間）")
@RestController
public class ReportController {

    /** 報表產生服務。 */
    private final ReportService reportService;

    /**
     * 以建構子注入 {@link ReportService}。
     *
     * @param reportService 報表產生服務
     */
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * 產生報表（內部刻意加上延遲，方便觀察 {@code LoggingAspect} 記錄到的執行時間）。
     *
     * @param name 報表的名稱／對象
     * @return 產生完成的報表內容（文字訊息）
     * @throws InterruptedException 模擬耗時處理的 Thread.sleep 被中斷時拋出
     */
    @Operation(summary = "產生報表", description = "刻意加上延遲，搭配 LoggingAspect 觀察方法執行耗時")
    @GetMapping("/report")
    String report(@RequestParam String name) throws InterruptedException {
        return reportService.generate(name);
    }
}
