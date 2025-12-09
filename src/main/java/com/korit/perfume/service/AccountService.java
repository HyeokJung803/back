package com.korit.perfume.service;


import com.korit.perfume.dto.ApiRespDto;
import com.korit.perfume.dto.account.ChangeNicknameReqDto;
import com.korit.perfume.dto.account.ChangePasswordReqDto;
import com.korit.perfume.dto.account.ChangeProfileImgReqDto;
import com.korit.perfume.entity.User;
import com.korit.perfume.mapper.UserMapper;
import com.korit.perfume.security.model.PrincipalUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class AccountService {

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private UserMapper userMapper;

    public ApiRespDto<?> changePassword(ChangePasswordReqDto reqDto, PrincipalUser principalUser) {
        Optional<User> userByUserId = userMapper.getUserByUserId(principalUser.getUserId());
        if (userByUserId.isEmpty()) {
            return new ApiRespDto<>(false, "존재하지 않는 사용자입니다.", null);
        }
        if (!Objects.equals(reqDto.getUserId(), principalUser.getUserId())) {
            return new ApiRespDto<>(false, "잘못된 요청입니다.", null);
        }
        if (!bCryptPasswordEncoder.matches(reqDto.getOldPassword(), userByUserId.get().getPassword())) {
            return new ApiRespDto<>(false, "기존 비밀번호가 일치하지 않습니다.", null);
        }
        if (bCryptPasswordEncoder.matches(reqDto.getNewPassword(), userByUserId.get().getPassword())) {
            return new ApiRespDto<>(false, "새 비밀번호는 기존 비밀번호와 달라야 합니다.", null);
        }
        int result = userMapper.updatePassword(reqDto.toEntity(bCryptPasswordEncoder));
        if (result != 1) {
            return new ApiRespDto<>(false, "문제가 발생했습니다.", null);
        }
        return new ApiRespDto<>(true, "비밀번호 변경이 완료되었습니다.\n다시 로그인 해주세요.", null);
    }

    public ApiRespDto<?> changeProfileImg(ChangeProfileImgReqDto reqDto, PrincipalUser principalUser) {
        Optional<User> userByUserId = userMapper.getUserByUserId(principalUser.getUserId());
        if (userByUserId.isEmpty()) {
            return new ApiRespDto<>(false, "존재하지 않는 사용자입니다.", null);
        }
        if (!Objects.equals(reqDto.getUserId(), principalUser.getUserId())) {
            return new ApiRespDto<>(false, "잘못된 요청입니다.", null);
        }
        int result = userMapper.updateProfileImg(reqDto.toEntity());
        if (result != 1) {
            return new ApiRespDto<>(false, "문제가 발생했습니다.", null);
        }
        return new ApiRespDto<>(true, "프로필 이미지가 변경되었습니다.", null);
    }

    public boolean changeNickname(ChangeNicknameReqDto reqDto, PrincipalUser principalUser) {
        if (principalUser == null || !principalUser.getUserId().equals(reqDto.getUserId())) {
            throw new IllegalArgumentException("잘못된 요청입니다.");
        }
        User user = User.builder()
                .userId(reqDto.getUserId())
                .nickname(reqDto.getNickname())
                .build();
        return userMapper.updateNickname(user) > 0;
    }
}