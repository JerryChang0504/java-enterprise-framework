package com.juitlearn.example.unit06.dto;

import com.juitlearn.example.unit06.entity.Member;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "回傳給前端的會員內容")
public record MemberResponse(

        @Schema(description = "會員 id，由伺服器產生", example = "1")
        Long id,

        @Schema(description = "會員姓名", example = "王小明")
        String name,

        @Schema(description = "會員 Email", example = "wang@example.com")
        String email
) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getName(), member.getEmail());
    }
}
