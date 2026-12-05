package com.juitlearn.example.unit08.controller;

import com.juitlearn.example.unit08.entity.Account;
import com.juitlearn.example.unit08.repository.AccountRepository;
import com.juitlearn.example.unit08.service.TransferService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TransferController {

    private final TransferService transferService;
    private final AccountRepository accountRepository;

    public TransferController(TransferService transferService, AccountRepository accountRepository) {
        this.transferService = transferService;
        this.accountRepository = accountRepository;
    }

    @GetMapping("/accounts")
    List<Account> accounts() {
        return accountRepository.findAll();
    }

    /**
     * fail=true 時會在轉帳中途丟出例外，觀察扣款是否也一併回滾（餘額應該維持不變）。
     */
    @PostMapping("/transfer")
    String transfer(@RequestParam String from, @RequestParam String to,
                     @RequestParam int amount,
                     @RequestParam(defaultValue = "false") boolean fail) {
        transferService.transfer(from, to, amount, fail);
        return "轉帳成功";
    }
}
