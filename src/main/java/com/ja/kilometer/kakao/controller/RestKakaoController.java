package com.ja.kilometer.kakao.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kakao.service.KakaoService;

@RestController
@RequestMapping("api/kakao")
public class RestKakaoController {

    @Autowired
    private KakaoService kakaoService;

    @RequestMapping("payReady")
    public RestResponseDto payReady(){
        RestResponseDto responseDto = new RestResponseDto();
        return responseDto;
    }
}
