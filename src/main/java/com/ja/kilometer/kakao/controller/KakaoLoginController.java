package com.ja.kilometer.kakao.controller;

import java.io.IOException;
import java.net.URLEncoder;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ja.kilometer.home.service.HomeService;
import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.kakao.dto.KakaoUserInfoResponseDto;
import com.ja.kilometer.kakao.service.KakaoLoginService;
import com.ja.kilometer.kdy.dto.UserDto;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
@RequestMapping("kakao")
public class KakaoLoginController {
    
    @Value("${kakao.client_id}")
    private String client_id;
    @Value("${kakao.redirect_uri}")
    private String redirect_uri;
    
    @Autowired
    private KakaoLoginService kakaoService;
    @Autowired
    private HomeService homeService;

    /**
     * 로그인 타입 파라미터 보내줘야 함
     * @param type
     * @param session
     * @return
     */
    @RequestMapping("login")
    public String login(@RequestParam("type")String type, HttpSession session){
        session.setAttribute("loginType", type);
        return "redirect:https://kauth.kakao.com/oauth/authorize?response_type=code&client_id=" + client_id + "&redirect_uri=" + redirect_uri;
    }
   
    @GetMapping("callback")
    public void callback(@RequestParam("code") String code, HttpSession session,
    HttpServletResponse servletResponse, RedirectAttributes redirectAttributes) throws IOException{
        String accessToken = kakaoService.getAccessTokenFromKakao(code);
        KakaoUserInfoResponseDto kakaoUserInfoResponseDto = kakaoService.getKakaoUserInfo(accessToken);
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println("==================================================");
        System.out.println("id  >>  " + kakaoUserInfoResponseDto.getId());
        System.out.println("email >>  " + kakaoUserInfoResponseDto.getKakaoAccount());
        System.out.println("profile >>  " + kakaoUserInfoResponseDto.getKakaoAccount());
        System.out.println("==================================================");
        System.out.println();
        System.out.println();
        System.out.println();
        
        String email = kakaoUserInfoResponseDto.getKakaoAccount().getEmail();
        session.setAttribute("kakaoUser", email);

        String type = (String)session.getAttribute("loginType");

        

        handleUserType(type, email, servletResponse, session,redirectAttributes );
    }
    
    private void handleUserType(String type, String email, HttpServletResponse servletResponse, HttpSession session , RedirectAttributes redirectAttributes) throws IOException {
        
        if (type.equals("parent")) {
            ParentUserDto parentUserDto = homeService.getParentUserInfo(email);
            if (parentUserDto == null) {
                String kakao = "카카오";
                // redirectAttributes.addAttribute("", session.getAttribute("kakoUser"));
                String momsLoginProcessUrl ="/moms/loginProcess?email="+email+"&register_sns="+URLEncoder.encode(kakao,"UTF-8") ; 
                servletResponse.sendRedirect(momsLoginProcessUrl);
            } else {
                servletResponse.sendRedirect("/moms/mainPage");
            }
        } else if (type.equals("user")) {
            UserDto userDto = homeService.getUserInfo(email);
            if (userDto == null) {
                servletResponse.sendRedirect("/user/registerPage");
            } else {
                session.setAttribute("userInfo", userDto);
                servletResponse.sendRedirect("/user/mainPage");
            }
        }
    }
}
