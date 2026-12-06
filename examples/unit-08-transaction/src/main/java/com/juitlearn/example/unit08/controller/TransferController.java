package com.juitlearn.example.unit08.controller;

import com.juitlearn.example.unit08.entity.Account;
import com.juitlearn.example.unit08.repository.AccountRepository;
import com.juitlearn.example.unit08.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 帳戶查詢與轉帳的 REST API，轉帳邏輯委派給 {@link TransferService} 以確保交易一致性。 */
@Tag(name = "Account", description = "帳戶與轉帳 API（@Transactional 交易示範）")
@RestController
public class TransferController {

    /** 轉帳業務邏輯服務（內含 @Transactional 交易範圍）。 */
    private final TransferService transferService;

    /** 帳戶資料存取介面，這裡只用來查詢列表。 */
    private final AccountRepository accountRepository;

    /**
     * 以建構子注入 {@link TransferService} 與 {@link AccountRepository}。
     *
     * @param transferService    轉帳服務
     * @param accountRepository  帳戶資料存取介面
     */
    public TransferController(TransferService transferService, AccountRepository accountRepository) {
        this.transferService = transferService;
        this.accountRepository = accountRepository;
    }

    /**
     * 查詢所有帳戶。
     *
     * @return 所有帳戶 Entity 的清單
     */
    @Operation(summary = "查詢所有帳戶")
    @GetMapping("/accounts")
    List<Account> accounts() {
        return accountRepository.findAll();
    }

    /**
     * 執行一次轉帳。fail=true 時會在轉帳中途丟出例外，觀察扣款是否也一併回滾（餘額應該維持不變）。
     *
     * @param from   轉出帳戶的 owner
     * @param to     轉入帳戶的 owner
     * @param amount 轉帳金額
     * @param fail   是否模擬轉帳中途發生例外，用來驗證 @Transactional 的 rollback 行為
     * @return 簡單的文字訊息，表示轉帳結果
     */
    @Operation(summary = "轉帳", description = "fail=true 會在轉帳中途模擬例外，驗證交易是否整筆回滾")
    @PostMapping("/transfer")
    String transfer(@RequestParam String from, @RequestParam String to,
                     @RequestParam int amount,
                     @RequestParam(defaultValue = "false") boolean fail) {
        transferService.transfer(from, to, amount, fail);
        return "轉帳成功";
    }
}
