package com.korit.perfume.controller;

import com.korit.perfume.dto.ApiRespDto;
import com.korit.perfume.dto.auth.SigninReqDto;
import com.korit.perfume.dto.auth.SignupReqDto;
import com.korit.perfume.entity.User;
import com.korit.perfume.security.jwt.JwtUtils;
import com.korit.perfume.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtils jwtUtils;

    public AuthController(AuthService authService, JwtUtils jwtUtils) {
        this.authService = authService;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/signin")
    public ApiRespDto<?> signin(@RequestBody SigninReqDto req) {
        Optional<User> userOpt = authService.loginCheck(req);
        if (userOpt.isEmpty()) return ApiRespDto.failed("아이디 또는 비밀번호 오류");
        User user = userOpt.get();
        String jwt = jwtUtils.generateToken(Long.valueOf(user.getUserId()), user.getEmail());
        return ApiRespDto.success(jwt);
    }

    @PostMapping("/signup")
    public ApiRespDto<?> signup(@RequestBody SignupReqDto req) {
        return authService.signup(req);
    }
}
