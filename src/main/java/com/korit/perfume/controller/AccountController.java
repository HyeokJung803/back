package com.korit.perfume.controller;

import com.korit.perfume.dto.ApiRespDto;
import com.korit.perfume.security.model.PrincipalUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {
    @GetMapping("/me")
    public ApiRespDto<?> me(@AuthenticationPrincipal PrincipalUser user) {
        return ApiRespDto.success(user);
    }
}

