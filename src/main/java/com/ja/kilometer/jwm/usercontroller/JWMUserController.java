package com.ja.kilometer.jwm.usercontroller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("user")
public class JWMUserController {

    @RequestMapping("parentConnection")
    public String parentConnection(){

        return "jwm/user/parentConnection";
    }
    


}
