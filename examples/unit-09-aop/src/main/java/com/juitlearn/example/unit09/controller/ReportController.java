package com.juitlearn.example.unit09.controller;

import com.juitlearn.example.unit09.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Report", description = "報表產生 API（搭配 @Around 切面示範記錄執行時間）")
@RestController
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "產生報表", description = "刻意加上延遲，搭配 LoggingAspect 觀察方法執行耗時")
    @GetMapping("/report")
    String report(@RequestParam String name) throws InterruptedException {
        return reportService.generate(name);
    }
}
