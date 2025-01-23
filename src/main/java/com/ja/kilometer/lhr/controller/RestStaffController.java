package com.ja.kilometer.lhr.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.lhr.dto.StaffDto;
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
        StudyCafeAdminDto studyCafeAdminDto = staffService.getStudyUserInfo(params);
        
        if(studyCafeAdminDto != null){
            session.setAttribute("studyCafeAdminInfo", studyCafeAdminDto);
            responseDto.add("studyCafeAdminDto", studyCafeAdminDto);
        }   
        
        return responseDto;
    }
    @RequestMapping("login")
    public RestResponseDto login(StaffDto params, HttpSession session){
        RestResponseDto responseDto = new RestResponseDto();
        Map<String,Object> map = staffService.getStaffInfo(params);
        if(map != null ){
            session.setAttribute("staffInfo", map);
            responseDto.add("staffInfo", map);
            responseDto.setResult("success");
        }else{
            responseDto.setResult("fail");
        }
        return responseDto;
    }

    @RequestMapping("nicknameCheck")
    public RestResponseDto nicknameCheck(@RequestParam("nickname")String nickname){
        RestResponseDto responseDto = new RestResponseDto();
        boolean isNickname = staffService.isNickname(nickname);
        if(isNickname == true){
            responseDto.setResult("success");
            responseDto.setReason("사용할 수 있는 닉네임이에요.");
        }else{
            responseDto.setResult("fail");
            responseDto.setReason("사용할 수 없는 닉네임이에요.");

        }
        return responseDto;
    }
    
    @GetMapping("getDashBoard")
    public RestResponseDto getDashBoard(){
        RestResponseDto responseDto = new RestResponseDto();
        List<Map<String,Object>> list = staffService.getStoresByRegio();
        responseDto.add("usersCount", staffService.getUsersCount());
        responseDto.add("storesCount", staffService.getStoresCount());
        responseDto.add("regiolist", list);
        responseDto.setResult("success");

        return responseDto;
    }
}
