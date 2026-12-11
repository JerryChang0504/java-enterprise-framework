package com.juitlearn.example.unit17c.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 上/下架請求。 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OnlineRequest {

    /** true 上架、false 下架。 */
    private boolean online;
}
