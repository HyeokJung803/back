package com.korit.perfume.security.handler;

import com.korit.perfume.entity.OAuth2User;
import com.korit.perfume.entity.User;
import com.korit.perfume.mapper.UserMapper;
import com.korit.perfume.repository.OAuth2UserRepository;
import com.korit.perfume.security.jwt.JwtUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private OAuth2UserRepository oAuth2UserRepository;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        DefaultOAuth2User defaultOAuth2User = (DefaultOAuth2User) authentication.getPrincipal();
        String provider = defaultOAuth2User.getAttribute("provider");
        String providerUserId = defaultOAuth2User.getAttribute("id");
        String email = defaultOAuth2User.getAttribute("email");

        Optional<OAuth2User> optionalOAuth2User = oAuth2UserRepository.getOAuth2UserByProviderAndProviderUserId(provider, providerUserId);

        if (optionalOAuth2User.isEmpty()) {
            response.sendRedirect("http://localhost:5173/auth/oauth2?provider=" + provider + "&providerUserId=" + providerUserId + "&email=" + email);
            return;
        }

        OAuth2User oAuth2User = optionalOAuth2User.get();

        Optional<User> optionalUser = userMapper.getUserByUserId(oAuth2User.getUserId());

        String accessToken = null;
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            accessToken = jwtUtils.generateToken(Long.valueOf(user.getUserId()), user.getEmail());
        }

        response.sendRedirect("http://localhost:5173/auth/oauth2/signin?accessToken=" + accessToken);
    }
}