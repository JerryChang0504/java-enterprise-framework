package com.juitlearn.example.unit06.dto;

import com.juitlearn.example.unit06.entity.Member;
import io.swagger.v3.oas.annotations.media.Schema;

/** 回傳給前端的會員資料 DTO，避免直接把 Entity 暴露出去。 */
@Schema(description = "回傳給前端的會員內容")
public record MemberResponse(

        /** 會員 id，由資料庫自動產生。 */
        @Schema(description = "會員 id，由伺服器產生", example = "1")
        Long id,

        /** 會員姓名。 */
        @Schema(description = "會員姓名", example = "王小明")
        String name,

        /** 會員 Email。 */
        @Schema(description = "會員 Email", example = "wang@example.com")
        String email
) {
    /**
     * 將 {@link Member} Entity 轉換成回應用的 DTO。
     *
     * @param member 來源 Entity
     * @return 轉換後的 MemberResponse
     */
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getName(), member.getEmail());
    }
}
