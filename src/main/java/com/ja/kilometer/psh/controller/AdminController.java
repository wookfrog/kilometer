package com.ja.kilometer.psh.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("cafe")
public class AdminController {

    @RequestMapping("loginPage")
    public String loginPage() {

        return "psh/loginPage";
    }

    @RequestMapping("roomPage")
    public String roomPage() {

        return "psh/roomPage";
    }

    @RequestMapping("adminChangeInfoPage")
    public String adminChangeInfoPage() {

        return "psh/adminChangeInfoPage";
    }
    
}
