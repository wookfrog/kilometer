package com.ja.kilometer.lhr.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;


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
    

}
