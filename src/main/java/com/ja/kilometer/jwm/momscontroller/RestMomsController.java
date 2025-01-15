package com.ja.kilometer.jwm.momscontroller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.jwm.momsservice.MomsService;

@RestController
@RequestMapping("api/moms")
public class RestMomsController {

    @Autowired
    private MomsService momsService;

    @RequestMapping("confirmnickname")
    public RestResponseDto confirmnickname(@RequestParam("nickname") String nickname){
        RestResponseDto responseDto = new RestResponseDto();
        responseDto.setResult("success");
        responseDto.add("isnickname",  momsService.confirmnickname(nickname));

        return responseDto;
    }



}
