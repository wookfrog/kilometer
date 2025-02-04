package com.ja.kilometer.kakao.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.kakao.service.KakaoMapService;

@RestController
@RequestMapping("api/kakaoMap")
public class KakaoMapController {
    
    @Autowired
    KakaoMapService kakaoMapService;
    
    @GetMapping("getCoordinates")
    public ResponseEntity<?> getMap(@RequestParam("address")String address){
        String result = kakaoMapService.getCoordinates(address);
        return ResponseEntity.ok(result);
    }

}
