package com.ja.kilometer.lhr.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.lhr.service.StaffService;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/staff")
public class RestStaffController {
    @Autowired
    StaffService staffService;

    // 테스트 용 로그인 체크
    @RequestMapping("userLogin")
    public RestResponseDto userLogin(UserDto params,HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        UserDto userInfo = staffService.getUserInfo(params);
        if(userInfo != null){
            responseDto.add("userDto", userInfo);  
            session.setAttribute("userInfo", userInfo);
        }
        
        return responseDto;
    }
    
    @RequestMapping("studyCafeLogin")
    public RestResponseDto studyCafeLogin(StudyCafeAdminDto params, HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        System.out.println("어드민 아이디 비밀번호 : " + params);
        StudyCafeAdminDto studyCafeAdminDto = staffService.getStudyUserInfo(params);
        System.out.println("어드민 정보 : " + studyCafeAdminDto);
        
        if(studyCafeAdminDto != null){
            session.setAttribute("studyCafeAdminInfo", studyCafeAdminDto);
            responseDto.add("studyCafeAdminDto", studyCafeAdminDto);
        }   
        
        return responseDto;
    }

}
