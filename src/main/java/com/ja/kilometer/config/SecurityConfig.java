package com.ja.kilometer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

// @Configuration
// @EnableWebSecurity
public class SecurityConfig {
    // @Bean
    // public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    //     http
    //         .authorizeHttpRequests((authorizeHttpRequests) -> authorizeHttpRequests
    //             .requestMatchers(HttpMethod.GET, "/**").permitAll()  // 모든 경로에 대해 접근을 허용
    //             .requestMatchers(HttpMethod.POST, "/**").permitAll()  // 모든 경로에 대해 접근을 허용
    //         )
    //         .formLogin().disable()  // 기본 폼 로그인 비활성화
    //         .oauth2Login().disable()  // OAuth2 로그인 비활성화
    //         .httpBasic().disable();  // HTTP Basic 인증 비활성화
    
    //     return http.build();  // SecurityFilterChain 반환
    // }
    
}
