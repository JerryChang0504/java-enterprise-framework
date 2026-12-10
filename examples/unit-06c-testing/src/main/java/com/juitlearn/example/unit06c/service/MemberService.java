package com.juitlearn.example.unit06c.service;

import com.juitlearn.example.unit06c.dto.MemberRequest;
import com.juitlearn.example.unit06c.entity.Member;
import com.juitlearn.example.unit06c.exception.DuplicateEmailException;
import com.juitlearn.example.unit06c.exception.MemberNotFoundException;
import com.juitlearn.example.unit06c.repository.MemberRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** 會員業務邏輯：這一層有「規則」，最適合用 Mockito 做單元測試。 */
@Service
public class MemberService {

    /** 會員資料存取。 */
    private final MemberRepository repository;

    /**
     * 建立服務。
     *
     * @param repository 會員資料存取
     */
    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    /**
     * 依主鍵查會員。
     *
     * @param id 會員主鍵
     * @return 會員
     * @throws MemberNotFoundException 查無會員時
     */
    public Member getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
    }

    /**
     * 依關鍵字搜尋姓名或 Email。
     *
     * @param keyword 關鍵字，不可為空白
     * @return 符合的會員（沒有時為空清單）
     * @throws IllegalArgumentException 關鍵字為空白時
     */
    public List<Member> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("keyword 不可為空");
        }
        String k = keyword.trim();
        return repository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(k, k);
    }

    /**
     * 新增會員；Email 不可重複。
     *
     * @param request 會員資料
     * @return 已儲存的會員
     * @throws DuplicateEmailException Email 已存在時
     */
    public Member create(MemberRequest request) {
        if (repository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }
        return repository.save(new Member(null, request.getName(), request.getEmail()));
    }

    /**
     * 刪除會員。
     *
     * @param id 會員主鍵
     * @throws MemberNotFoundException 查無會員時
     */
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new MemberNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
