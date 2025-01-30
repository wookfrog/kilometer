package com.ja.kilometer.kakao.service;


import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.ja.kilometer.kakao.dto.KakaoApproveResponseDto;
import com.ja.kilometer.kakao.dto.KakaoResponseDto;
import com.ja.kilometer.kakao.dto.KakaopayRequestDto;

@Service
public class KakaoPayService {

    @Autowired
    private RestTemplate restTemplate;
    private final String KAKAO_PAY_READY_URL = "https://open-api.kakaopay.com/online/v1/payment/ready";
    private final String KAKAO_PAY_APPROVE_URL = "https://open-api.kakaopay.com/online/v1/payment/approve";
    private final String SECRET_KEY = "DEVB390AB6AB9E6412CEF26E109DF02C06DA2EBB";
    private KakaoResponseDto kakaoResponseDto;
    private KakaoApproveResponseDto kakaoApprove;
    private String partner_order_id;
    private String partner_user_id;
    


    private HttpHeaders getHeaders(){
        HttpHeaders httpHeaders = new HttpHeaders();
        String auth = "SECRET_KEY " + SECRET_KEY;
        httpHeaders.set("Authorization", auth);
        httpHeaders.set("Content-type", "application/json");
        return httpHeaders;
    }


     /**
     * 결제 준비
     * @return
     */
    public KakaoResponseDto KakaopayReady(KakaopayRequestDto readyRequestDto){
        Map<String,Object> requestBody = new HashMap<>();
        partner_order_id = readyRequestDto.getPartner_order_id();
        partner_user_id = readyRequestDto.getPartner_user_id();
        requestBody.put("cid", "TC0ONETIME");
        requestBody.put("partner_order_id", partner_order_id);
        requestBody.put("partner_user_id", partner_user_id);
        requestBody.put("item_name", readyRequestDto.getItem_name());
        requestBody.put("item_code", readyRequestDto.getItem_code());
        requestBody.put("quantity", 1);
        requestBody.put("total_amount", readyRequestDto.getTotal_amount());
        requestBody.put("vat_amount", 0);
        requestBody.put("tax_free_amount", 0);
        requestBody.put("approval_url", "http://localhost:8888/api/kakaoPay/success");
        requestBody.put("fail_url", "http://localhost:8888/api/kakaoPay/fail");
        requestBody.put("cancel_url", "http://localhost:8888/api/kakaoPay/cancel");

        HttpEntity<Map<String,Object>> requestEntity = new HttpEntity<>(requestBody, this.getHeaders()); 

        kakaoResponseDto = restTemplate.postForObject(
            KAKAO_PAY_READY_URL, 
            requestEntity,
            KakaoResponseDto.class);
        
        return kakaoResponseDto;
    }

    /**
     * 결제 완료 승인
     * @param kakaoApproveResponseDto
     * @param pgToken
     * @return
     */
    public KakaoApproveResponseDto KakaoPayApprove(String pgToken){
        Map<String,Object> requestBody = new HashMap<>();
        requestBody.put("cid", "TC0ONETIME");
        requestBody.put("tid", kakaoResponseDto.getTid());
        requestBody.put("partner_order_id", partner_order_id);
        requestBody.put("partner_user_id", partner_user_id);
        requestBody.put("pg_token", pgToken);
        HttpEntity<Map<String,Object>> requestEntity = new HttpEntity<>(requestBody, this.getHeaders()); 
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println(requestEntity);
        System.out.println();
        System.out.println();
        System.out.println();

        kakaoApprove = restTemplate.postForObject(
            KAKAO_PAY_APPROVE_URL, 
            requestEntity,
            KakaoApproveResponseDto.class);
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println(kakaoApprove);
        System.out.println();
        System.out.println();
        System.out.println();

        return kakaoApprove;

    }

}
