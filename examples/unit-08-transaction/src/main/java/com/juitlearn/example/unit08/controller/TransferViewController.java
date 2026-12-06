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

    private final TransferService transferService;
    private final AccountRepository accountRepository;

    public TransferViewController(TransferService transferService, AccountRepository accountRepository) {
        this.transferService = transferService;
        this.accountRepository = accountRepository;
    }

    @GetMapping("/web/accounts")
    String list(Model model) {
        model.addAttribute("accounts", accountRepository.findAll());
        return "accountList";
    }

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
