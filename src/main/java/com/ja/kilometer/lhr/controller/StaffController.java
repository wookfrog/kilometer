package com.ja.kilometer.lhr.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.kdy.dto.UserDto;

import jakarta.servlet.http.HttpSession;


@Controller
@RequestMapping("staff")
public class StaffController {

    
    @RequestMapping("login")
    public String login() {

        return "lhr/staffLoginPage";
    }

    @RequestMapping("main")
    public String main(Model model) {
        
        return "lhr/staffMainPage";
    }

    @RequestMapping("kiloTalkNotion")
    public String kiloTalkNotion(HttpSession session){
        UserDto userinfo = (UserDto)session.getAttribute("userInfo");
        if (userinfo == null) {
            return "redirect:/home/login";
        }
        return "lhr/kiloTalkNotion";
    }
    

}
