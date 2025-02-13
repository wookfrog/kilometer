package com.ja.kilometer.home.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.home.service.HomeService;
import com.ja.kilometer.kdy.dto.UserDto;

import jakarta.servlet.http.HttpSession;


@Controller
public class HomeController {

    @Value("${kakao.client_id}")
    private String client_id;
    @Value("${kakao.redirect_uri}")
    private String redirect_uri;

    @Autowired
    private HomeService homeService;

    @RequestMapping("/")
    public String home() {
        return "redirect:/home/login";
    }

    @RequestMapping("/home/login")
    public String loginPage(){
        return "home/welcome";
    }
    
    @RequestMapping("/home/main")
    public String main(HttpSession session, Model model){
        UserDto userInfo = (UserDto)session.getAttribute("userInfo");
        model.addAttribute("userInfo", userInfo);
        return "home/main";
    }

    @RequestMapping("/home/studyCafeAdminLogout")
    public String studyCafeAdminLogout(HttpSession session){
        session.invalidate();
        return "psh/loginPage";
    }  

    @RequestMapping("/kakao/kakaopay/fail")
    public String payFail(){
        return "kakao/kakaoPayFail";
    }

    @RequestMapping("/kakao/kakaopay/cancle")
    public String payCancel(){
        return "kakao/kakaoPayCancel";
    }

    @RequestMapping("/user/myPage")
    public String myPage(HttpSession session, Model model){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }
        model.addAttribute("userInfo", userDto);
        
        return"kdy/myPage";
    }

    @RequestMapping("/user/nicknameUpdate")
    public String nicknameUpate(HttpSession session){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }
        return "kdy/nicknameUpdate";
    }
    
    @RequestMapping("/user/logout")
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/home/login";
    }
    
    // 킬로토크 메인 페이지
    @RequestMapping("/user/kiloTalk")
    public String kiloTalk(HttpSession session, Model model){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }
        model.addAttribute("kiloTalkList", homeService.getUserKiloTalks());
        return "lhr/kiloTalkMain";
    }
    
    // 킬로토크 상세페이지
    @RequestMapping("/user/kiloTalkDetail/{id}")
    public String kiloTalkDetail(HttpSession session, Model model, @PathVariable("id")int id){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }
        homeService.addReadCount(id);
        model.addAttribute("kiloTalkDetail", homeService.getKiloTalkDetail(id));
        model.addAttribute("userInfo", userDto);
        model.addAttribute("likeCount", homeService.getKiloTalkLikeCount(id));
        return "lhr/kiloTalkDetail";
    }


    
    // 킬로토크 쓰기 페이지
    @RequestMapping("/user/kiloTalkWrite")
    public String kiloTalkWrite(HttpSession session){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }

        return "lhr/kiloTalkWrite";
    }
    

    @RequestMapping("/user/virtual-study-room")
    public String virtualStudyRoom(){
        return "lhr/kilotalk";
    }

    // 유저 체크인 리스트
    @RequestMapping("/user/checkInList")
    public String checkInList(HttpSession session){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if(userDto == null){
            return "redirect:/home/login";
        }
        return "kdy/checkInList";
    }

    // 마이페이지 내 글
    @RequestMapping("/user/myKiloTalk")
    public String myKiloTalk(HttpSession session, Model model){
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if (userDto == null) {
            return "redirect:/home/login";
        }
        model.addAttribute("myKiloTalkList", homeService.getMyKiloTalks(userDto.getId()));
        model.addAttribute("myCommentKiloTalkList", homeService.getMyCommentKiloTalks(userDto.getId()));
        return "lhr/myKiloTalk";
    }
    
    @RequestMapping("/user/userPointHistory")
    public String userPointHistory(HttpSession session) {
        UserDto userDto = (UserDto) session.getAttribute("userInfo");
        if (userDto == null) {
            return "redirect:/home/login";
        }
        return "lhr/userPointHistory";
    }
    
}
