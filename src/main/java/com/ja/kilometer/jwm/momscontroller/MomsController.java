package com.ja.kilometer.jwm.momscontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.jwm.momsservice.MomsService;

@Controller
@RequestMapping("moms")
public class MomsController {

    @Autowired
    private MomsService momsService;

    @RequestMapping("")
    public String welcomemoms(){

        return "redirect:/moms/welcomeMoms";
    }

    @RequestMapping("welcomeMoms")
    public String welcomeMoms(){

        return "jwm/moms/welcomemoms";
    }

    @RequestMapping("loginPage")
    public String momsLoginPage(){
        return "jwm/moms/loginPage";
    }

    @RequestMapping("mainPage")
    public String mainPage(){
        return "jwm/moms/mainPage";
    }
    @RequestMapping("naverlogincallback")
    public String naverlogincallback(){
        return "jwm/moms/naverlogincallback";
    }

    @RequestMapping("loginProcess")
    public String loginProcess(@RequestParam("email") String email){
        // System.out.println(email);
        ParentUserDto parentUserDto = momsService.findParentUserByEmail(email);
        // System.out.println(parentUserDto);
        if(parentUserDto == null){

            return "jwm/moms/simpleRegistration";
        }

        return "redirect:/moms/mainPage";
    }

    @RequestMapping("registerProcess")
    public String registerProcess(){
        
        return "redirect:/moms/mainPage";
    }






}
