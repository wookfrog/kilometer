package com.ja.kilometer.lhr.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.lhr.service.StaffService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/staff")
public class RestStaffController {
    @Autowired
    StaffService staffService;

    // 테스트 용 로그인 체크
    @RequestMapping("userLogin")
    public RestResponseDto userLogin(UserDto userDto,HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = staffService.getUserInfo(userDto);
        if(userDto != null){
            responseDto.add("userDto", userInfo);  
            session.setAttribute("userInfo", userInfo);
        }

        return responseDto;
    }

}
