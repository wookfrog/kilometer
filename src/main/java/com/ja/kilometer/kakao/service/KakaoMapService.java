package com.ja.kilometer.kakao.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;



@Service
public class KakaoMapService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${kakao.rest_key}")
    private String restKey;
    private final String MAP_URL = "https://dapi.kakao.com/v2/local/search/address.json";


    public String getCoordinates(String address) {
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + restKey);

        // URL 파라미터에 주소를 인코딩하여 추가
        String url = MAP_URL + "?query=" + address;

        // HttpEntity는 헤더만 담으면 됨
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // getForEntity 사용
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        
        return response.getBody();
    }
}
