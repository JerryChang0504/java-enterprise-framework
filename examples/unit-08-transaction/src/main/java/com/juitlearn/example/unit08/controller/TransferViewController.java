package com.juitlearn.example.unit08.controller;

import com.juitlearn.example.unit08.repository.AccountRepository;
import com.juitlearn.example.unit08.service.TransferException;
import com.juitlearn.example.unit08.service.TransferService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 瀏覽器可直接操作的 JSP 畫面，示範 {@link TransferService} 的轉帳
 * （含模擬中途失敗、觀察 @Transactional 回滾）；跟 {@link TransferController}
 * （REST API，路徑 /accounts、/transfer）並存，共用同一個 Service／Repository。
 */
@Controller
public class TransferViewController {

    /** 轉帳業務邏輯服務，與 {@link TransferController} 共用同一份實例。 */
    private final TransferService transferService;

    /** 帳戶資料存取介面，這裡只用來查詢列表。 */
    private final AccountRepository accountRepository;

    /**
     * 以建構子注入 {@link TransferService} 與 {@link AccountRepository}。
     *
     * @param transferService   轉帳服務
     * @param accountRepository 帳戶資料存取介面
     */
    public TransferViewController(TransferService transferService, AccountRepository accountRepository) {
        this.transferService = transferService;
        this.accountRepository = accountRepository;
    }

    /**
     * 顯示帳戶列表畫面（含轉帳表單）。
     *
     * @param model 用來把資料傳給 JSP 的 Model
     * @return 視圖名稱 accountList（對應 accountList.jsp）
     */
    @GetMapping("/web/accounts")
    String list(Model model) {
        model.addAttribute("accounts", accountRepository.findAll());
        return "accountList";
    }

    /**
     * 處理轉帳表單送出的請求：呼叫 {@link TransferService} 執行轉帳，
     * 並把成功／失敗（回滾）訊息連同最新帳戶列表一起顯示在同一頁，
     * 讓學員直接在畫面上看到 @Transactional 的回滾效果。
     *
     * @param fromOwner       轉出帳戶的 owner
     * @param toOwner         轉入帳戶的 owner
     * @param amount          轉帳金額
     * @param simulateFailure 是否勾選「模擬轉帳中途失敗」
     * @param model           用來把結果訊息與最新帳戶列表傳給 JSP 的 Model
     * @return 視圖名稱 accountList（對應 accountList.jsp）
     */
    @PostMapping("/web/accounts/transfer")
    String transfer(@RequestParam String fromOwner,
                     @RequestParam String toOwner,
                     @RequestParam int amount,
                     @RequestParam(defaultValue = "false") boolean simulateFailure,
                     Model model) {
        try {
            transferService.transfer(fromOwner, toOwner, amount, simulateFailure);
            model.addAttribute("message", "轉帳成功：" + fromOwner + " → " + toOwner + "（" + amount + "）");
        } catch (TransferException ex) {
            model.addAttribute("error", "轉帳失敗，交易已回滾：" + ex.getMessage());
        }
        model.addAttribute("accounts", accountRepository.findAll());
        return "accountList";
    }
}
