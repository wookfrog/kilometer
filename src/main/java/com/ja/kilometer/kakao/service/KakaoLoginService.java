package com.ja.kilometer.kakao.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.ja.kilometer.kakao.dto.KakaoTokenResponseDto;
import com.ja.kilometer.kakao.dto.KakaoUserInfoResponseDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class KakaoLoginService {

    private String clientId;
    private final String KAUTH_TOKEN_URL_HOST;
    private final String KAUTH_USER_URL_HOST;
    
    @Autowired
    public KakaoLoginService(@Value("${kakao.client_id}")String clientId) {
        this.clientId = clientId;
        KAUTH_TOKEN_URL_HOST = "https://kauth.kakao.com/oauth/token";
        KAUTH_USER_URL_HOST = "https://kapi.kakao.com/v2/user/me";
    }

    public String getAccessTokenFromKakao(String code) {

        // HTTP 헤더 설정
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded");

        // 요청 파라미터 설정 (query string 형태)
        String body = "grant_type=authorization_code" +
                    "&client_id=" + clientId + // 클라이언트 ID
                    "&redirect_uri=" + "http://localhost:8888/kakao/callback" + // 등록된 리다이렉트 URI
                    "&code=" + code; // 인증 코드

        // HTTP 요청 엔티티 생성 (헤더 + 바디)
        HttpEntity<String> request = new HttpEntity<>(body, headers);
        
        // RestTemplate 생성
        RestTemplate restTemplate = new RestTemplate();

        // POST 요청 보내기 (응답 데이터를 KakaoTokenResponseDto로 매핑)
        ResponseEntity<KakaoTokenResponseDto> response = restTemplate.postForEntity(KAUTH_TOKEN_URL_HOST, request, KakaoTokenResponseDto.class);

        // 응답 처리
        KakaoTokenResponseDto kakaoTokenResponseDto = response.getBody();

        if (kakaoTokenResponseDto == null) {
            throw new RuntimeException("Kakao response is null");
        }

        // 로그로 응답 값 출력
        log.info(" [Kakao Service] Access Token ------> {}", kakaoTokenResponseDto.getAccess_token());
        log.info(" [Kakao Service] Refresh Token ------> {}", kakaoTokenResponseDto.getRefresh_token());
        log.info(" [Kakao Service] Scope ------> {}", kakaoTokenResponseDto.getScope());

        return kakaoTokenResponseDto.getAccess_token();
    }

    public KakaoUserInfoResponseDto getKakaoUserInfo(String accessToken) {

        // HTTP 헤더 설정
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken); // Bearer Token 방식
        headers.set(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded");

        // HTTP 요청 엔티티 생성 (헤더만 포함)
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // RestTemplate 생성
        RestTemplate restTemplate = new RestTemplate();

        // GET 요청 보내기 (응답 데이터를 KakaoUserInfoResponseDto로 매핑)
        ResponseEntity<KakaoUserInfoResponseDto> response = restTemplate.exchange(
                KAUTH_USER_URL_HOST,
                HttpMethod.POST,
                request,
                KakaoUserInfoResponseDto.class
        );

        // 응답 처리
        KakaoUserInfoResponseDto userInfo = response.getBody();

        if (userInfo == null) {
            throw new RuntimeException("Failed to retrieve user info from Kakao");
        }

        // 로그로 사용자 정보 출력

        return userInfo;
    }


}
