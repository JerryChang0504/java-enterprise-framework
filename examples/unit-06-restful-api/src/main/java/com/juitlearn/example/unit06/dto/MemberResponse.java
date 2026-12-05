package com.juitlearn.example.unit06.dto;

import com.juitlearn.example.unit06.entity.Member;

public record MemberResponse(Long id, String name, String email) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getName(), member.getEmail());
    }
}
