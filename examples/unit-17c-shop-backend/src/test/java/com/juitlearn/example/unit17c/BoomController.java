package com.juitlearn.example.unit17c;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 只在測試中存在的 Controller：故意丟出非預期例外，用來驗證 500 兜底處理與 log。 */
@RestController
class BoomController {

    /**
     * 故意失敗。
     *
     * @return 不會正常回傳
     */
    @GetMapping("/api/test/boom")
    String boom() {
        throw new IllegalStateException("secret-internal-detail");
    }
}
