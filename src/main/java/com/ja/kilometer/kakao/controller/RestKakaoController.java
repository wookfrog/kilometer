package com.ja.kilometer.kakao.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.jwm.momsservice.MomsService;
import com.ja.kilometer.kakao.dto.KakaoApproveResponseDto;
import com.ja.kilometer.kakao.dto.KakaoResponseDto;
import com.ja.kilometer.kakao.dto.KakaopayRequestDto;
import com.ja.kilometer.kakao.service.KakaoPayService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/kakaoPay")
public class RestKakaoController {

    @Autowired
    private KakaoPayService kakaoPayService;
    @Autowired
    private MomsService momsService;

    /**
     * 카카오페이 준비
     * 정상 요청이면 url 넘겨 받음
     * pc, 모바일 url 각각 있음
     * @param params
     * @return
     */
    @RequestMapping("Ready")
    public RestResponseDto payReady(@RequestBody KakaopayRequestDto params){
        RestResponseDto responseDto = new RestResponseDto();
        
        KakaoResponseDto kakaoResponseDto = kakaoPayService.KakaopayReady(params);
        responseDto.add("kakaoPay", kakaoResponseDto);

        return responseDto;
    }

    @RequestMapping("success")
    public void sucess(HttpSession session,@RequestParam("pg_token")String pgToken, Model model, HttpServletResponse response)throws IOException{
        KakaoApproveResponseDto approveResponseDto = kakaoPayService.KakaoPayApprove(pgToken);
        System.out.println(approveResponseDto);
        if(approveResponseDto.getItem_code().equals("1")){

            System.out.println("관리자쪽카카오페이");
            
        }

        if(approveResponseDto.getItem_code().equals("2")){
            System.out.println("맘쪽카카오페이");
            ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
            momsService.rechargePoint(parentUserDto.getId(),Integer.parseInt(approveResponseDto.getPartner_order_id()),approveResponseDto.getAmount().getTotal());
            




            String redirectUrl = "/moms/momPointPage?isKakaoRedirect=1";
            response.sendRedirect(redirectUrl);
        }
    }


    @RequestMapping("fail")
    public void fail(HttpServletResponse response) throws IOException{
        response.sendRedirect("/kakao/kakaopay/fail");
    }

    @RequestMapping("cancel")
    public void cancel(HttpServletResponse response) throws IOException{
        response.sendRedirect("/kakao/kakaopay/cancel");
    }
    
}
