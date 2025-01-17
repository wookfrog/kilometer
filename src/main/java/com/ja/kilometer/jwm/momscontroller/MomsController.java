package com.ja.kilometer.jwm.momscontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.jwm.momsservice.MomsService;

import jakarta.servlet.http.HttpSession;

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
    public String mainPage(Model model, HttpSession session){
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        int parent_id = parentUserDto.getId();
        model.addAttribute("userInfo",  momsService.userInfoMap(parent_id));

        System.out.println(momsService.userInfoMap(parent_id));


        return "jwm/moms/mainPage";
    }




    @RequestMapping("naverlogincallback")
    public String naverlogincallback(){
        return "jwm/moms/naverlogincallback";
    }

    @RequestMapping("loginProcess")
    public String loginProcess(Model model,HttpSession session ,@RequestParam("email") String email , @RequestParam("register_sns") String register_sns){
        // System.out.println(email);
        // System.out.println(register_sns);
        ParentUserDto parentUserDto = momsService.findParentUserByEmail(email);
        // System.out.println(parentUserDto);
        if(parentUserDto == null){

            return "jwm/moms/simpleRegistration";
        }
        if (!parentUserDto.getRegister_sns().equals(register_sns)) {
           
            model.addAttribute("alreadyParentInfo", parentUserDto);
            return "jwm/moms/alreadyRegistrationPage";
        }

        session.setAttribute("parentUser", parentUserDto);

        return "redirect:/moms/mainPage";   
    }
    
    
    @RequestMapping("simpleRegistration")
    public String simpleRegistration(ParentUserDto parentUserDto){
        
        return "jwm/moms/simpleRegistration";
    }
    
    @RequestMapping("nicknameInputPage")
    public String nicknameInputPage(ParentUserDto parentUserDto){

        
        return "jwm/moms/nicknameInputPage";
    }

    @RequestMapping("registerProcess")
    public String registerProcess(HttpSession session,ParentUserDto parentUserDto){
        momsService.insertParentUser(parentUserDto);
        session.setAttribute("parentUser", momsService.findParentUserByEmail(parentUserDto.getEmail()));

        return "redirect:/moms/registerComplete";
    }

    @RequestMapping("registerComplete")
    public String registerComplete(){

        return "jwm/moms/registerCompletePage";
    }


    @RequestMapping("reportPage")
    public String reportPage(HttpSession session, Model model){

        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        int parent_id = parentUserDto.getId();
        model.addAttribute("userInfo",  momsService.userInfoMap(parent_id));
        return "jwm/moms/reportPage";
    }

    @RequestMapping("momchancePage")
    public String momchancePage(HttpSession session , Model model){
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        int parent_id = parentUserDto.getId();
        model.addAttribute("userInfo",  momsService.userInfoMap(parent_id));
        return "jwm/moms/momchancePage";
    }

    @RequestMapping("appendChild")
    public String appendChild(){


        return "jwm/moms/appendChild";
    }

    @RequestMapping("childrenSelectPage")
    public String childrenSelectPage(HttpSession session , Model model){

        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        int parent_id = parentUserDto.getId();

        model.addAttribute("parentChildrenListInfo",  momsService.parentChildrenInfoList(parent_id));
        System.out.println(momsService.parentChildrenInfoList(parent_id));

        return "jwm/moms/childrenSelectPage";
    }

    @RequestMapping("setupPage")
    public String setupPage(){

        return "jwm/moms/setupPage";
    }

    @RequestMapping("logoutProcess")
    public String logoutProcess(HttpSession session){
        session.invalidate();
        return "redirect:/moms/loginPage";
    }



}
