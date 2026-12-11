package com.juitlearn.example.unit17c.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.info.GitProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 版本資訊 API（公開）。回傳版本號、建置時間與 git commit，前端頁尾會顯示，
 * 回報問題時一起提供版本，就能對應到正確的程式碼。
 * 資料來自建置時產生的 build-info.properties 與 git.properties；從 IDE 直接執行、尚未建置時回傳 unknown。
 */
@RestController
@RequestMapping("/api/version")
@Tag(name = "Version", description = "版本資訊（公開）")
@SecurityRequirements
public class VersionController {

    /** 建置資訊（可能不存在）。 */
    private final BuildProperties build;

    /** git 資訊（可能不存在）。 */
    private final GitProperties git;

    /**
     * 建立 Controller。
     *
     * @param build 建置資訊提供者
     * @param git git 資訊提供者
     */
    public VersionController(ObjectProvider<BuildProperties> build, ObjectProvider<GitProperties> git) {
        this.build = build.getIfAvailable();
        this.git = git.getIfAvailable();
    }

    /**
     * 回傳版本資訊。
     *
     * @return version、commit、branch、buildTime
     */
    @GetMapping
    @Operation(summary = "後端版本、git commit 與建置時間")
    public Map<String, String> version() {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("version", build == null ? "unknown" : build.getVersion());
        info.put("commit", git == null ? "unknown" : git.getShortCommitId());
        info.put("branch", git == null || git.getBranch() == null ? "unknown" : git.getBranch());
        info.put("buildTime", build == null || build.getTime() == null ? "unknown" : build.getTime().toString());
        return info;
    }
}
