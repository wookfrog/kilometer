package com.ja.kilometer.home;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/")
public class HomeController {

    @RequestMapping("/")
    public String home() {
        return "redirect:/welcom/home";
    }

    @RequestMapping("welcom/home")
    public String welcom() {
        return "home/home";
    }
    
}
