package com.juitlearn.example.unit06.service;

import com.juitlearn.example.unit06.entity.Member;
import com.juitlearn.example.unit06.exception.MemberNotFoundException;
import com.juitlearn.example.unit06.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<Member> listAll() {
        return memberRepository.findAll();
    }

    public Member get(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }

    public Member create(String name, String email) {
        return memberRepository.save(new Member(name, email));
    }

    public Member update(Long id, String name, String email) {
        Member member = get(id);
        member.setName(name);
        member.setEmail(email);
        return memberRepository.save(member);
    }

    public void delete(Long id) {
        if (!memberRepository.existsById(id)) {
            throw new MemberNotFoundException(id);
        }
        memberRepository.deleteById(id);
    }
}
