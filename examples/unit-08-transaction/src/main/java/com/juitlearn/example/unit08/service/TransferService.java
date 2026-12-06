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

    /** 帳戶的 Spring Data JPA 存取介面。 */
    private final AccountRepository accountRepository;

    /**
     * 以建構子注入 {@link AccountRepository}。
     *
     * @param accountRepository 帳戶資料存取介面
     */
    public TransferService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * 執行一次轉帳：從 fromOwner 扣款、往 toOwner 加錢，整個方法在同一個交易範圍內執行。
     * simulateFailure=true 時會在扣款完成、加錢之前故意丟出例外，觀察扣款是否也一併回滾。
     *
     * @param fromOwner       轉出帳戶的 owner
     * @param toOwner         轉入帳戶的 owner
     * @param amount          轉帳金額
     * @param simulateFailure 是否模擬轉帳中途發生例外
     * @throws TransferException 當帳戶不存在、餘額不足，或模擬失敗被觸發時丟出
     */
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
