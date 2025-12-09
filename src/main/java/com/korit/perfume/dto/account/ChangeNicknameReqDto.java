package com.korit.perfume.dto.account;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChangeNicknameReqDto {
    private Integer userId;
    private String nickname;
}