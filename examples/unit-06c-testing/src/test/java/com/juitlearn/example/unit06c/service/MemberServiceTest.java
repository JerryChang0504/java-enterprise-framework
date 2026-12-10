package com.juitlearn.example.unit06c.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.juitlearn.example.unit06c.dto.MemberRequest;
import com.juitlearn.example.unit06c.entity.Member;
import com.juitlearn.example.unit06c.exception.DuplicateEmailException;
import com.juitlearn.example.unit06c.exception.MemberNotFoundException;
import com.juitlearn.example.unit06c.repository.MemberRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** MemberService 的單元測試：Repository 用 Mockito 假造，不啟動 Spring、不連資料庫，速度最快。 */
@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    /** 假的 Repository。 */
    @Mock
    private MemberRepository repository;

    /** 受測的 Service（假 Repository 會自動注入）。 */
    @InjectMocks
    private MemberService service;

    /** 查得到時回傳會員。 */
    @Test
    @DisplayName("依 id 查詢：找得到就回傳會員")
    void getByIdReturnsMember() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Member(1L, "王小明", "wang@example.com")));

        Member result = service.getById(1L);

        assertThat(result.getName()).isEqualTo("王小明");
    }

    /** 查無資料要丟出例外。 */
    @Test
    @DisplayName("依 id 查詢：查無資料拋出 MemberNotFoundException")
    void getByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(MemberNotFoundException.class)
                .hasMessageContaining("99");
    }

    /** 關鍵字會先去除前後空白再查詢。 */
    @Test
    @DisplayName("搜尋：關鍵字去除前後空白後才查詢")
    void searchTrimsKeyword() {
        when(repository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase("wang", "wang"))
                .thenReturn(List.of(new Member(1L, "王小明", "wang@example.com")));

        List<Member> result = service.search("  wang ");

        assertThat(result).hasSize(1);
    }

    /** 關鍵字為 null、空字串、空白時都要拒絕，而且不能去查資料庫。 */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    @DisplayName("搜尋：關鍵字為 null／空字串／空白時拋出 IllegalArgumentException")
    void searchRejectsBlankKeyword(String keyword) {
        assertThatThrownBy(() -> service.search(keyword)).isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(any(), any());
    }

    /** 新增成功時，存進 Repository 的資料要是請求的內容。 */
    @Test
    @DisplayName("新增：用 ArgumentCaptor 檢查存進去的內容")
    void createSavesRequestedData() {
        when(repository.existsByEmail("a@example.com")).thenReturn(false);
        when(repository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(new MemberRequest("Alice", "a@example.com"));

        ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Alice");
        assertThat(captor.getValue().getEmail()).isEqualTo("a@example.com");
    }

    /** Email 重複時要拒絕，而且不能儲存。 */
    @Test
    @DisplayName("新增：Email 重複拋出 DuplicateEmailException，且不儲存")
    void createRejectsDuplicateEmail() {
        when(repository.existsByEmail("a@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new MemberRequest("Alice", "a@example.com")))
                .isInstanceOf(DuplicateEmailException.class);

        verify(repository, never()).save(any());
    }

    /** 刪除不存在的會員要丟例外，不能呼叫刪除。 */
    @Test
    @DisplayName("刪除：查無會員拋出例外，且不執行刪除")
    void deleteThrowsWhenMissing() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(5L)).isInstanceOf(MemberNotFoundException.class);

        verify(repository, never()).deleteById(any());
    }
}
