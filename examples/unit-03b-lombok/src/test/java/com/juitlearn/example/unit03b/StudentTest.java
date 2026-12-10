package com.juitlearn.example.unit03b;

import static org.assertj.core.api.Assertions.assertThat;

import com.juitlearn.example.unit03b.after.Student;
import org.junit.jupiter.api.Test;

/**
 * 驗證 Lombok 版 Student 與手寫版 Student 的行為一致。
 */
class StudentTest {

    /** Lombok 產生的 getter 與 builder 可以正常運作。 */
    @Test
    void lombokBuilderAndGettersWork() {
        Student s = Student.builder().id(1L).name("王小明").major("資訊工程學系").build();

        assertThat(s.getId()).isEqualTo(1L);
        assertThat(s.getName()).isEqualTo("王小明");
        assertThat(s.getMajor()).isEqualTo("資訊工程學系");
    }

    /** Lombok 的 equals 以欄位值比較（手寫版需要自己寫 equals 才會有同樣行為）。 */
    @Test
    void lombokEqualsComparesFields() {
        Student a = Student.builder().id(1L).name("A").major("M").build();
        Student b = Student.builder().id(1L).name("A").major("M").build();

        assertThat(a).isEqualTo(b);
    }

    /** 手寫版建構子與 Lombok 版 builder 產生的欄位值相同。 */
    @Test
    void handWrittenAndLombokHoldSameValues() {
        com.juitlearn.example.unit03b.before.Student before =
                new com.juitlearn.example.unit03b.before.Student(1L, "王小明", "資訊工程學系");
        Student after = Student.builder().id(1L).name("王小明").major("資訊工程學系").build();

        assertThat(before.getName()).isEqualTo(after.getName());
        assertThat(before.getMajor()).isEqualTo(after.getMajor());
    }
}
