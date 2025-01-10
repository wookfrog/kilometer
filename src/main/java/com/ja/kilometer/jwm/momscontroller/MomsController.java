package com.ja.kilometer.jwm.momscontroller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("moms")
public class MomsController {

    @RequestMapping("loginPage")
    public String momsLoginPage(){


        return "jwm/moms/loginPage";
    }

    @RequestMapping("mainPage")
    public String mainPage(){



        return "jwm/moms/mainPage";
    }
    @RequestMapping("loginProcess")
    public String loginProcess(){



        return "redirect:/moms/mainPage";
    }







}
