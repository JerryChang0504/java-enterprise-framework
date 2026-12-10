package com.juitlearn.example.unit08b.service;

import com.juitlearn.example.unit08b.dto.MemberRequest;
import com.juitlearn.example.unit08b.entity.Member;
import com.juitlearn.example.unit08b.exception.NotFoundException;
import com.juitlearn.example.unit08b.repository.MemberRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** 會員業務邏輯。 */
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
     * 查全部會員。
     *
     * @return 會員清單
     */
    public List<Member> findAll() {
        return repository.findAll();
    }

    /**
     * 依關鍵字搜尋姓名或 Email。
     *
     * @param keyword 關鍵字
     * @return 符合的會員（沒有時為空清單）
     */
    public List<Member> search(String keyword) {
        return repository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword);
    }

    /**
     * 新增會員。
     *
     * @param request 會員資料
     * @return 已儲存的會員
     */
    public Member create(MemberRequest request) {
        return repository.save(new Member(null, request.getName(), request.getEmail()));
    }

    /**
     * 刪除會員。
     *
     * @param id 會員主鍵
     * @throws NotFoundException 查無會員時
     */
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("查無會員 id=" + id);
        }
        repository.deleteById(id);
    }
}
