package com.juitlearn.example.unit08.service;

import com.juitlearn.example.unit08.entity.Account;
import com.juitlearn.example.unit08.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 示範 @Transactional：轉帳的「扣款」與「加錢」要嘛一起成功、要嘛一起
 * 失敗。若扣款完成後、加錢前丟出例外，整筆交易應該回滾成轉帳前的狀態。
 */
@Service
public class TransferService {

    private final AccountRepository accountRepository;

    public TransferService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public void transfer(String fromOwner, String toOwner, int amount, boolean simulateFailure) {
        Account from = accountRepository.findById(fromOwner)
                .orElseThrow(() -> new TransferException("查無帳戶：" + fromOwner));
        Account to = accountRepository.findById(toOwner)
                .orElseThrow(() -> new TransferException("查無帳戶：" + toOwner));

        if (from.getBalance() < amount) {
            throw new TransferException("餘額不足");
        }

        from.setBalance(from.getBalance() - amount);
        accountRepository.save(from);

        if (simulateFailure) {
            // 模擬扣款完成後、入帳前發生錯誤；@Transactional 會讓上面的扣款也一併回滾。
            throw new TransferException("模擬轉帳中途發生錯誤，整筆交易應回滾");
        }

        to.setBalance(to.getBalance() + amount);
        accountRepository.save(to);
    }
}
