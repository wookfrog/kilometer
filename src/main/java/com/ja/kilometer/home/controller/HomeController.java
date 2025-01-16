package com.ja.kilometer.home.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;


@Controller
public class HomeController {

    @Value("${kakao.client_id}")
    private String client_id;
    @Value("${kakao.redirect_uri}")
    private String redirect_uri;

    @RequestMapping("/")
    public String home() {
        return "redirect:/welcome/home";
    }

    @RequestMapping("/welcome/home")
    public String welcome() {
        return "home/welcome";
    }

    @RequestMapping("/home/login")
    public String loginPage(){
        return "home/login";
    }
    
    @RequestMapping("/home/main")
    public String main(HttpSession session){
        return "home/main";
    }

}
