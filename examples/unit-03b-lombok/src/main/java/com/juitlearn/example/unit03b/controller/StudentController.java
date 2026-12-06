package com.juitlearn.example.unit03b.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 同時回傳「手寫版」與「Lombok 版」的 Student，讓學員直接在瀏覽器／
 * Swagger 以外的方式比對兩邊序列化出來的 JSON 內容完全一樣——
 * 證明 Lombok 只是省去手打程式碼，執行期的行為跟手寫版沒有差異。
 */
@RestController
public class StudentController {

    /**
     * 建立一組手寫版與 Lombok 版的學生資料並回傳，方便比對 JSON 結果。
     *
     * @return 包含 before／after 兩個版本的 Map，序列化後的 JSON 內容應完全相同
     */
    @GetMapping("/students/compare")
    Map<String, Object> compare() {
        com.juitlearn.example.unit03b.before.Student before =
                new com.juitlearn.example.unit03b.before.Student(1L, "王小明", "資訊工程學系");

        com.juitlearn.example.unit03b.after.Student after =
                com.juitlearn.example.unit03b.after.Student.builder()
                        .id(1L)
                        .name("王小明")
                        .major("資訊工程學系")
                        .build();

        return Map.of(
                "before", before,
                "after", after,
                "note", "before／after 的 JSON 內容應完全相同"
                        + "（Jackson 序列化是靠 getter，不是靠 toString()）；"
                        + "兩邊 toString() 的「格式」不同（手寫版是自訂格式，"
                        + "Lombok 版是 Student(id=.., name=.., major=..) 的預設格式），"
                        + "這是正常的，不影響 JSON 輸出。"
        );
    }
}
