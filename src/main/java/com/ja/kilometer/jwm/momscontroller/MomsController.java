package com.ja.kilometer.jwm.momscontroller;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ja.kilometer.jwm.dto.MomChanceDto;
import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.jwm.momsservice.MomsService;
import com.ja.kilometer.jwm.userservice.JWMUserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("moms")
public class MomsController {

    @Autowired
    private MomsService momsService;
    private JWMUserService jwmUserService;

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

        


        return "jwm/moms/mainPage";
    }




    @RequestMapping("naverlogincallback")
    public String naverlogincallback(){
        return "jwm/moms/naverlogincallback";
    }

    @RequestMapping("loginProcess")
    public String loginProcess(Model model,HttpSession session ,@RequestParam("email") String email , @RequestParam(value =  "register_sns" , required = false) String register_sns){
        ParentUserDto parentUserDto = momsService.findParentUserByEmail(email);
        // System.out.println(email);

        if(parentUserDto == null){

            return "jwm/moms/simpleRegistration";
        }
        // if (!parentUserDto.getRegister_sns().equals(register_sns)) {
           
        //     model.addAttribute("alreadyParentInfo", parentUserDto);
        //     return "jwm/moms/alreadyRegistrationPage";
        // }

        session.setAttribute("parentUser", parentUserDto);

        return "redirect:/moms/mainPage";   
    }
    
    
    @RequestMapping("simpleRegistration")
    public String simpleRegistration(HttpSession session, ParentUserDto parentUserDto){
        String kakaoEmail =(String)session.getAttribute("kakaoUser") ;
        System.out.println(kakaoEmail);
        System.out.println(parentUserDto);

        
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

        MomChanceDto momChanceDto = momsService.notReceivedMomChance(parent_id);
        MomChanceDto underwayMomchance = momsService.findUnderwayMomchanceByParentId(parent_id);
        if(momChanceDto != null){
            Date createdAt = momChanceDto.getCreated_at();
            Date now = new Date();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(now);
            calendar.add(Calendar.HOUR_OF_DAY, -24);
            Date oneDayAgo = calendar.getTime();
            
            if(createdAt.before(oneDayAgo)){
                System.out.println("24시간이 지나서 맘찬스 소멸");
                jwmUserService.rejectMomchance(momChanceDto.getId());

            }else{
                // System.out.println(momChanceDto);

                model.addAttribute("momchance", momChanceDto);
            }

        }
        if(underwayMomchance != null){
            System.out.println(underwayMomchance);
            model.addAttribute("underwayMomchance", underwayMomchance);
        }

        model.addAttribute("userInfo",  momsService.userInfoMap(parent_id));

        return "jwm/moms/momchancePage";
    }

    
    @RequestMapping("savingHistory")
    public String savingHistory(@RequestParam("id") int momchanceId){

        return "jwm/moms/savingHistory";
    }





    @RequestMapping("appendChild")
    public String appendChild(){


        return "jwm/moms/appendChild";
    }

    @RequestMapping("childrenSelectPage")
    public String childrenSelectPage( HttpSession session , Model model){
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        model.addAttribute("parentUserInfo", parentUserDto);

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


    @RequestMapping("myInfoPage")
    public String myInfoPage(HttpSession session , Model model){
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        model.addAttribute("parentUserInfo", parentUserDto);


        return "jwm/moms/myInfoPage";
    }

    @RequestMapping("momchanceSendPage")
    public String momchanceSendPage(HttpSession session , Model model){
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        int parent_id = parentUserDto.getId();
        model.addAttribute("userInfo",  momsService.userInfoMap(parent_id));




        return "jwm/moms/momchanceSendPage";
    }

    @RequestMapping("deleteParentUser")
    public String deleteParentUser(HttpSession session){
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        momsService.deleteParentUser( parentUserDto.getId());
        return "redirect:/moms/loginPage";
    }

    @RequestMapping("momchanceSendProcess")
    public String momchanceSendProcess(Model model,HttpSession session , @RequestParam("user_id") int user_id , MomChanceDto momchance){
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        momsService.insertMomChance(parentUserDto.getId(), user_id, momchance);
        int parent_id = parentUserDto.getId();

        model.addAttribute("userInfo",  momsService.userInfoMap(parent_id));
        model.addAttribute("momchance", momchance);
        return "jwm/moms/momchanceSendCompletePage";
    }


    @RequestMapping("deleteSendMomChance")
    public String deleteSendMomChance(@RequestParam("id") int id){

        momsService.deleteMomChance(id);
        return "redirect:/moms/momchancePage";
    }
    


    @RequestMapping("alramPage")
    public String alramPage(HttpSession session , Model model){
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        model.addAttribute("alramInfoList",  momsService.findAlramByParentId(parentUserDto.getId()) );
        

        return "jwm/moms/alramPage";
    }

    @RequestMapping("notificationPage")
    public String notificationPage(){

        return "jwm/moms/notificationPage";
    }

    @RequestMapping("inquiryPage")
    public String inquiryPage(){


        return "jwm/moms/inquiryPage";
    }


    @RequestMapping("momPointPage")
    public String momPointPage(HttpSession session,Model model,@RequestParam(value = "isKakaoRedirect" , required = false) Integer isKakaoRedirect ){
        ParentUserDto parentUserDto =(ParentUserDto) session.getAttribute("parentUser");
        model.addAttribute("walletInfo", momsService.getMyWallet(parentUserDto.getId())) ;
        model.addAttribute("pointList", momsService.getAllRechargePoint()) ;
        model.addAttribute("isKakaoRedirect", isKakaoRedirect);
        // System.out.println( momsService.getAllRechargePoint());

        return "jwm/moms/momPointPage";
    }

    @RequestMapping("rechargeCompletePage")
    public String rechargeCompletePage(){
        
        // System.out.println(id);

        return "jwm/moms/rechargeCompletePage";
    }






}
