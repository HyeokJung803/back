package com.korit.perfume.service;

import com.korit.perfume.dto.ApiRespDto;
import com.korit.perfume.dto.oauth2.OAuth2MergeReqDto;
import com.korit.perfume.dto.oauth2.OAuth2SignupReqDto;
import com.korit.perfume.entity.OAuth2User;
import com.korit.perfume.entity.User;
import com.korit.perfume.mapper.UserMapper; // ⭐ UserMapper 사용으로 변경
import com.korit.perfume.repository.OAuth2UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class OAuth2AuthService {

    // ⭐ UserMapper 사용
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OAuth2UserRepository oAuth2UserRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Transactional(rollbackFor = Exception.class)
    public ApiRespDto<?> mergeAccount(OAuth2MergeReqDto oAuth2MergeReqDto) {
        Optional<User> optionalUser = userMapper.getUserByUsername(oAuth2MergeReqDto.getUsername());
        if (optionalUser.isEmpty()) {
            return ApiRespDto.failed("사용자 정보를 확인하세요.");
        }

        User user = optionalUser.get();

        Optional<OAuth2User> optionalOAuth2User =
                oAuth2UserRepository.getOAuth2UserByProviderAndProviderUserId(
                        oAuth2MergeReqDto.getProvider(),
                        oAuth2MergeReqDto.getProviderUserId()
                );
        if (optionalOAuth2User.isPresent()) {
            return ApiRespDto.failed("이 계정은 이미 소셜 계정과 연동되어 있습니다.");
        }

        if (!bCryptPasswordEncoder.matches(oAuth2MergeReqDto.getPassword(), user.getPassword())) {
            return ApiRespDto.failed("사용자 정보를 확인하세요.");
        }

        try {
            int result = oAuth2UserRepository.addOAuth2User(oAuth2MergeReqDto.toOAuth2User(user.getUserId()));
            if (result != 1) {
                throw new RuntimeException("OAuth2 사용자 정보 연동에 실패했습니다.");
            }
            return ApiRespDto.success("성공적으로 계정 연동이 되었습니다.");
        } catch (Exception e) {
            return ApiRespDto.failed("계정 연동 중 오류가 발생했습니다 :" + e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ApiRespDto<?> signup(OAuth2SignupReqDto oAuth2SignupReqDto) {
        Optional<User> userByUsername = userMapper.getUserByUsername(oAuth2SignupReqDto.getUsername());
        if (userByUsername.isPresent()) {
            return ApiRespDto.failed("이미 존재하는 아이디 입니다.");
        }
        Optional<User> userByEmail = userMapper.getUserByEmail(oAuth2SignupReqDto.getEmail());
        if (userByEmail.isPresent()) {
            return ApiRespDto.failed("이미 존재하는 이메일 입니다.");
        }

        Optional<OAuth2User> optionalOAuth2User =
                oAuth2UserRepository.getOAuth2UserByProviderAndProviderUserId(
                        oAuth2SignupReqDto.getProvider(),
                        oAuth2SignupReqDto.getProviderUserId()
                );
        if (optionalOAuth2User.isPresent()) {
            return ApiRespDto.failed("이 계정은 이미 소셜 계정과 연동되어 있습니다.");
        }

        try {
            User user = oAuth2SignupReqDto.toEntity(bCryptPasswordEncoder); // 1. User 객체 먼저 생성

            int insertResult = userMapper.addUser(user);
            if (insertResult != 1) {
                throw new RuntimeException("회원 정보 추가에 실패했습니다.");
            }

            int oauth2InsertResult = oAuth2UserRepository.addOAuth2User(oAuth2SignupReqDto.toOAuth2User(user.getUserId()));
            if (oauth2InsertResult != 1) {
                throw new RuntimeException("OAuth2 사용자 정보 추가에 실패했습니다.");
            }

            return ApiRespDto.success("정상적으로 회원가입이 되었습니다.");
        } catch (Exception e) {
            return ApiRespDto.failed("회원가입 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
}