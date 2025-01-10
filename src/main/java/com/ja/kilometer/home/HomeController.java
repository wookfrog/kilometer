package com.ja.kilometer.home;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
public class HomeController {

    @RequestMapping("/")
    public String home() {
        return "redirect:/welcome/home";
    }

    @RequestMapping("/welcome/home")
    public String welcome() {
        return "home/welcome";
    }

    @RequestMapping("/home/login")
    public String login() {
        return "home/login";
    }
    
    @RequestMapping("/home/main")
    public String main(){
        return "home/main";
    }
}
