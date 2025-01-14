package com.ja.kilometer.kakao.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.ja.kilometer.kakao.dto.KakaoTokenResponseDto;
import com.ja.kilometer.kakao.dto.KakaoUserInfoResponseDto;

import io.netty.handler.codec.http.HttpHeaderValues;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class KakaoService {

    private String clientId;
    private final String KAUTH_TOKEN_URL_HOST;
    private final String KAUTH_USER_URL_HOST;
    
    @Autowired
    public KakaoService(@Value("${kakao.client_id}")String clientId) {
        this.clientId = clientId;
        KAUTH_TOKEN_URL_HOST = "https://kauth.kakao.com/oauth/token";
        KAUTH_USER_URL_HOST = "https://kapi.kakao.com/v2/user/me";
    }

    // // 카카오 로그인을 통해 발급받은 인가 코드로부터 액세스 토큰을 발급받는 메소드
    // public String getAccessTokenFromKakao(String code) {
    //     // WebClient를 통해 POST 요청을 보내고, 응답을 KakaoTokenResponseDto 객체로 받아옴
    //     KakaoTokenResponseDto kakaoTokenResponseDto = WebClient.create(KAUTH_TOKEN_URL_HOST)
    //             .post() // POST 요청
    //             .uri(uriBuilder -> uriBuilder   
    //                     .scheme("https")    // https 프로토콜
    //                     .path("oauth/token")    // 요청할 엔드포인트 설정
    //                     .queryParam("grant_type", "authorization_code") // 인증 코드 방식으로 access token을 발급 요청 
    //                     .queryParam("client_id", clientId)  // 카카오 디벨로퍼에서 발급받은 클라이언트 ID
    //                     .queryParam("redirect_uri", "http://localhost:8888/kakao/callback")  // 카카오 디벨로퍼에서 등록한 리다이렉트 URI
    //                     .queryParam("code", code)   // 클라이언트가 제공받은 Authorization Code 추가
    //                     .build(true))  // URI 빌드 (true는 RFC 3986 표준에 맞게 인코딩 설정)
    //             // HTTP 요청 헤더에 Content-Type을 설정 (Kakao API는 application/x-www-form-urlencoded를 요구)
    //             .header(HttpHeaders.CONTENT_TYPE, HttpHeaderValues.APPLICATION_X_WWW_FORM_URLENCODED.toString())
    //             .retrieve() // 요청을 보내고 서버 응답을 수신 준비
    //             // 서버 응답이 4xx Client Error인 경우, RuntimeException을 발생시킴
    //             .onStatus(HttpStatusCode::is4xxClientError, clientResponse -> {
    //                 return clientResponse.bodyToMono(String.class)
    //                         .flatMap(errorBody -> {
    //                             log.error("4xx Error Body: {}", errorBody);
    //                             return Mono.error(new RuntimeException("Invalid Parameter"));
    //                         });
    //             })
    //             // 서버 응답이 5xx Server Error인 경우, RuntimeException을 발생시킴
    //             .onStatus(HttpStatusCode::is5xxServerError, clientResponse -> {
    //                 return clientResponse.bodyToMono(String.class)
    //                         .flatMap(errorBody -> {
    //                             log.error("5xx Error Body: {}", errorBody);
    //                             return Mono.error(new RuntimeException("Internal Server Error"));
    //                         });
    //             })
    //             // 서버 응답을 KakaoTokenResponseDto 객체로 역직렬화 
    //             .bodyToMono(KakaoTokenResponseDto.class)
    //             // 동기 방식으로 결과를 즉시 반환(주의: block()은 비동기 처리의 장점을 제한할 수 있음)
    //             .block();
    //     System.out.println();
    //     System.out.println();
    //     System.out.println();
    //     System.out.println("======================================");
    //     System.out.println(kakaoTokenResponseDto);
    //     System.out.println("======================================");
    //     System.out.println();
    //     System.out.println();
    //     System.out.println();

    //             log.info(" [Kakao Service] Access Token ------> {}", kakaoTokenResponseDto.getAccess_token());
    //             log.info(" [Kakao Service] Refresh Token ------> {}", kakaoTokenResponseDto.getRefresh_token());
    //             //제공 조건: OpenID Connect가 활성화 된 앱의 토큰 발급 요청인 경우 또는 scope에 openid를 포함한 추가 항목 동의 받기 요청을 거친 토큰 발급 요청인 경우
    //             log.info(" [Kakao Service] Id Token ------> {}", kakaoTokenResponseDto.getId_token());
    //             log.info(" [Kakao Service] Scope ------> {}", kakaoTokenResponseDto.getScope());
                
    //     return kakaoTokenResponseDto.getAccess_token();
    // }

    public String getAccessTokenFromKakao(String code) {
        // 요청 URL
        String url = "https://kauth.kakao.com/oauth/token";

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
        ResponseEntity<KakaoTokenResponseDto> response = restTemplate.postForEntity(url, request, KakaoTokenResponseDto.class);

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
        // 요청 URL
        String url = "https://kapi.kakao.com/v2/user/me";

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
                url,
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
