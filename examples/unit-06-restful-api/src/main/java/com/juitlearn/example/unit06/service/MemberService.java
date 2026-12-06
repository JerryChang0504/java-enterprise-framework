package com.juitlearn.example.unit06.service;

import com.juitlearn.example.unit06.entity.Member;
import com.juitlearn.example.unit06.exception.MemberNotFoundException;
import com.juitlearn.example.unit06.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 會員業務邏輯服務。
 * Controller（REST／JSP 兩種）都透過這層呼叫資料存取，自己不直接碰 Repository。
 */
@Service
public class MemberService {

    /** 會員的 Spring Data JPA 存取介面。 */
    private final MemberRepository memberRepository;

    /**
     * 以建構子注入 {@link MemberRepository}。
     *
     * @param memberRepository 會員資料存取介面
     */
    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    /**
     * 查詢所有會員。
     *
     * @return 所有會員 Entity 的清單
     */
    public List<Member> listAll() {
        return memberRepository.findAll();
    }

    /**
     * 依 id 查詢單一會員，查不到就丟出 {@link MemberNotFoundException}。
     *
     * @param id 會員 id
     * @return 對應的會員 Entity
     */
    public Member get(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }

    /**
     * 新增一筆會員資料。
     *
     * @param name  會員姓名
     * @param email 會員 Email
     * @return 儲存後的會員 Entity（含伺服器產生的 id）
     */
    public Member create(String name, String email) {
        return memberRepository.save(new Member(name, email));
    }

    /**
     * 更新指定 id 的會員姓名與 Email。
     *
     * @param id    要更新的會員 id
     * @param name  新的姓名
     * @param email 新的 Email
     * @return 更新後的會員 Entity
     */
    public Member update(Long id, String name, String email) {
        Member member = get(id);
        member.setName(name);
        member.setEmail(email);
        return memberRepository.save(member);
    }

    /**
     * 刪除指定 id 的會員，查不到就丟出 {@link MemberNotFoundException}。
     *
     * @param id 要刪除的會員 id
     */
    public void delete(Long id) {
        if (!memberRepository.existsById(id)) {
            throw new MemberNotFoundException(id);
        }
        memberRepository.deleteById(id);
    }
}
