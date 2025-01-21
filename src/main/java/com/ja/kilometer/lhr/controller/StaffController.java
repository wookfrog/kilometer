package com.ja.kilometer.lhr.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.lhr.service.StaffService;


@Controller
@RequestMapping("staff")
public class StaffController {

    @Autowired
    private StaffService staffService;

    
    @RequestMapping("login")
    public String login() {

        return "lhr/staffLoginPage";
    }

    @RequestMapping("main")
    public String main(Model model) {
        
        return "lhr/staffMainPage";
    }
    

}
