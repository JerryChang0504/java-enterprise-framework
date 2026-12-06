# unit-03b-lombok

## 這個範例示範什麼

用同一個 `Student`（學號／姓名／科系）類別寫兩個版本：

- `com.juitlearn.example.unit03b.before.Student`：完全手寫，getter／
  setter／建構子／`toString()`／`equals()`／`hashCode()` 都自己打。
- `com.juitlearn.example.unit03b.after.Student`：欄位完全相同，但用
  `@Data` + `@NoArgsConstructor` + `@AllArgsConstructor` + `@Builder`
  讓 Lombok 自動產生所有方法，另外示範 `@Builder` 的串接寫法。

`StudentController` 的 `/students/compare` 端點會同時建立兩個版本的
一筆資料並回傳，JSON 內容應該完全一樣（Jackson 靠 getter 序列化，不是
靠 `toString()`）。

## 怎麼執行

1. 用 VS Code 開啟這個資料夾（裝好 Extension Pack for Java 跟 Lombok
   的 VS Code 擴充套件），在 `Unit03bApplication` 上方按 `Run`；或在
   終端機下 `mvn spring-boot:run`。
2. 瀏覽器開 `http://localhost:8080/students/compare`，對照
   `before`／`after` 兩個欄位的 JSON 內容。
3. 直接比較 `before/Student.java` 跟 `after/Student.java` 兩個檔案的
   行數跟內容，感受 Lombok 省下多少樣板程式碼。

## 對應講義

[docs/unit-03b-lombok/README.md](../../docs/unit-03b-lombok/README.md)
