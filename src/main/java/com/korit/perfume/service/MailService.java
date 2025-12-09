package com.korit.perfume.service;

import com.korit.perfume.dto.ApiRespDto;
import com.korit.perfume.dto.SendMailReqDto;
import com.korit.perfume.entity.User;
import com.korit.perfume.mapper.UserMapper;
import com.korit.perfume.security.jwt.JwtUtils;
import com.korit.perfume.security.model.PrincipalUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class MailService {

    @Autowired
    private JavaMailSender javaMailSender;

    // ⭐ UserMapper 사용
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    public ApiRespDto<?> sendMail(SendMailReqDto sendMailReqDto, PrincipalUser principalUser) {
        if (!principalUser.getEmail().equals(sendMailReqDto.getEmail())) {
            return new ApiRespDto<>(false, "잘못된 요청 입니다.", null);
        }

        Optional<User> optionalUser = userMapper.getUserByEmail(sendMailReqDto.getEmail());
        if (optionalUser.isEmpty()) {
            return new ApiRespDto<>(false, "존재하지 않는 이메일 입니다.", null);
        }

        User user = optionalUser.get();

        if (user.getIsVerified()) {
            return new ApiRespDto<>(false, "이미 인증 완료된 계정입니다.", null);
        }

        String verifyToken = jwtUtils.generateVerifyToken(user.getUserId());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("이메일 인증 입니다.");
        message.setText("링크를 클릭하여 인증을 완료해주세요: "
                + "http://localhost:8080/mail/verify?verifyToken=" + verifyToken);

        javaMailSender.send(message);

        return new ApiRespDto<>(true, "이메일 전송이 완료되었습니다.", null);
    }

    public Map<String, Object> verify(String token) {
        Claims claims;
        try {
            claims = jwtUtils.parseClaims(token);
            String subject = claims.getSubject();
            if (!"VerifyToken".equals(subject)) {
                return Map.of("status", false, "message", "잘못된 요청입니다.");
            }

            Integer userId = Integer.parseInt(claims.get("id").toString());
            Optional<User> optionalUser = userMapper.getUserByUserId(userId);
            if (optionalUser.isEmpty()) {
                return Map.of("status", false, "message", "존재하지 않는 사용자입니다.");
            }

            User user = optionalUser.get();
            if (user.getIsVerified()) {
                return Map.of("status", false, "message", "이미 인증 완료된 메일입니다.");
            } else {
                int result = userMapper.markVerified(userId);
                if (result == 1) {
                    return Map.of("status", true, "message", "이메일 인증이 완료되었습니다.");
                } else {
                    return Map.of("status", false, "message", "DB 업데이트 실패.");
                }
            }
        } catch (ExpiredJwtException e) {
            return Map.of("status", false, "message", "인증 시간이 만료된 요청입니다. \n인증 메일을 다시 요청하세요.");
        } catch (Exception e) {
            return Map.of("status", false, "message", "잘못된 요청입니다.\n인증 메일을 다시 요청하세요.");
        }
    }
}