package com.korit.perfume.service;

import com.korit.perfume.dto.ApiRespDto;
import com.korit.perfume.dto.auth.SigninReqDto;
import com.korit.perfume.dto.auth.SignupReqDto;
import com.korit.perfume.entity.User;
import com.korit.perfume.mapper.UserMapper; // ⭐ UserMapper 사용
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    public Optional<User> loginCheck(SigninReqDto req) {
        Optional<User> user = userMapper.getUserByUsername(req.getUsername());
        if (user.isPresent() && bCryptPasswordEncoder.matches(req.getPassword(), user.get().getPassword())) {
            return user;
        }
        return Optional.empty();
    }

    public ApiRespDto<?> signup(SignupReqDto req) {
        User user = req.toEntity(bCryptPasswordEncoder);
        userMapper.addUser(user);
        return ApiRespDto.success("회원가입 성공");
    }
}