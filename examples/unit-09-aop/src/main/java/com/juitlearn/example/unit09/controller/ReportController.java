package com.juitlearn.example.unit09.controller;

import com.juitlearn.example.unit09.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/report")
    String report(@RequestParam String name) throws InterruptedException {
        return reportService.generate(name);
    }
}
