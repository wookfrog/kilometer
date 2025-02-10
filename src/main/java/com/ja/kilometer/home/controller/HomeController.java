package com.ja.kilometer.home.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.security.SecurityProperties.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ja.kilometer.kdy.dto.UserDto;

import jakarta.servlet.http.HttpSession;


@Controller
public class HomeController {

    @Value("${kakao.client_id}")
    private String client_id;
    @Value("${kakao.redirect_uri}")
    private String redirect_uri;

    @RequestMapping("/")
    public String home() {
        return "redirect:/home/login";
    }

    @RequestMapping("/home/login")
    public String loginPage(){
        return "home/welcome";
    }
    
    @RequestMapping("/home/main")
    public String main(HttpSession session, Model model){
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        model.addAttribute("userInfo", userInfo);
        return "home/main";
    }

    @RequestMapping("/home/studyCafeAdminLogout")
    public String studyCafeAdminLogout(HttpSession session){
        session.invalidate();
        return "psh/loginPage";
    }  

    @RequestMapping("/kakao/kakaopay/fail")
    public String payFail(){
        return "kakao/kakaoPayFail";
    }

    @RequestMapping("/kakao/kakaopay/cancle")
    public String payCancel(){
        return "kakao/kakaoPayCancel";
    }

    @RequestMapping("/user/myPage")
    public String myPage(HttpSession session, Model model){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }
        model.addAttribute("userInfo", userDto);
        
        return"kdy/myPage";
    }

    @RequestMapping("/user/nicknameUpdate")
    public String nicknameUpate(HttpSession session){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }
        return "kdy/nicknameUpdate";
    }
    
    @RequestMapping("/user/logout")
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/home/login";
    }
    
    @RequestMapping("/user/virtual-study-room")
    public String virtualStudyRoom(){
        return "lhr/janusTest";
    }

    @RequestMapping("/user/checkInList")
    public String checkInList(HttpSession session){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }
        return "kdy/checkInList";
    }
}
