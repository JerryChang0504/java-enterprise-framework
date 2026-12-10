package com.juitlearn.example.unit08;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.juitlearn.example.unit08.entity.Account;
import com.juitlearn.example.unit08.repository.AccountRepository;
import com.juitlearn.example.unit08.service.TransferException;
import com.juitlearn.example.unit08.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 交易（@Transactional）整合測試：重點是「中途失敗時整筆回滾」。
 */
@SpringBootTest
@AutoConfigureMockMvc
class TransferServiceTest {

    /** 轉帳服務。 */
    @Autowired
    private TransferService transferService;

    /** 帳戶資料存取。 */
    @Autowired
    private AccountRepository accountRepository;

    /** 模擬 HTTP 請求的工具。 */
    @Autowired
    private MockMvc mockMvc;

    /** 每個測試前都把 alice 重設為 1000、bob 重設為 500，避免測試之間互相影響。 */
    @BeforeEach
    void resetAccounts() {
        accountRepository.save(new Account("alice", 1000));
        accountRepository.save(new Account("bob", 500));
    }

    /**
     * 查詢帳戶餘額。
     *
     * @param owner 帳戶擁有人
     * @return 目前餘額
     */
    private int balanceOf(String owner) {
        return accountRepository.findById(owner).orElseThrow().getBalance();
    }

    /** 正常轉帳：alice 扣款、bob 入帳，總額不變。 */
    @Test
    void transferMovesMoney() {
        transferService.transfer("alice", "bob", 300, false);

        assertThat(balanceOf("alice")).isEqualTo(700);
        assertThat(balanceOf("bob")).isEqualTo(800);
    }

    /** 扣款後模擬失敗：交易回滾，兩個帳戶的餘額都和轉帳前一樣。 */
    @Test
    void simulatedFailureRollsBackEverything() {
        assertThatThrownBy(() -> transferService.transfer("alice", "bob", 300, true))
                .isInstanceOf(TransferException.class);

        assertThat(balanceOf("alice")).isEqualTo(1000);
        assertThat(balanceOf("bob")).isEqualTo(500);
    }

    /** 餘額不足時拋出例外，且不更動任何餘額。 */
    @Test
    void insufficientBalanceIsRejected() {
        assertThatThrownBy(() -> transferService.transfer("bob", "alice", 9999, false))
                .isInstanceOf(TransferException.class)
                .hasMessageContaining("餘額不足");

        assertThat(balanceOf("bob")).isEqualTo(500);
    }

    /** 轉給不存在的帳戶要拋例外。 */
    @Test
    void unknownAccountIsRejected() {
        assertThatThrownBy(() -> transferService.transfer("alice", "nobody", 10, false))
                .isInstanceOf(TransferException.class)
                .hasMessageContaining("查無帳戶");
    }

    /**
     * JSP 畫面：失敗時頁面顯示「交易已回滾」的錯誤訊息。
     *
     * @throws Exception MockMvc 執行例外
     */
    @Test
    void webShowsRollbackMessage() throws Exception {
        mockMvc.perform(post("/web/accounts/transfer")
                        .param("fromOwner", "alice").param("toOwner", "bob")
                        .param("amount", "100").param("simulateFailure", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("accountList"))
                .andExpect(model().attributeExists("error"));

        assertThat(balanceOf("alice")).isEqualTo(1000);
    }
}
