package com.ja.kilometer.jwm.usercontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.jwm.userservice.JWMUserService;
import com.ja.kilometer.kdy.dto.UserDto;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("user")
public class JWMUserController {

    @Autowired
    private JWMUserService jwmUserService;

    @RequestMapping("parentConnection")
    public String parentConnection(){


        return "jwm/user/parentConnection";
    }
    @RequestMapping("momchance")
    public String momchance(){

        return "jwm/user/momchance";
    }
    
    @RequestMapping("momchanceHistory")
    public String momchanceHistory(){

        return "jwm/user/momchanceHistory";
    }


}
