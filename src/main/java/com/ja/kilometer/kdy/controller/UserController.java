package com.ja.kilometer.kdy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.kdy.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("user")
public class UserController {

  @Autowired
  private UserService userService;
  
  @RequestMapping("registerPage")
  public String userRegisterPage(HttpSession session, Model model){
    // 이메일 값
    String email = (String)session.getAttribute("email");
    model.addAttribute("email", email);
    return "kdy/registerPage";
  }
  
  @RequestMapping("userRegisterProcess")
  public String userRegisterProcess(Model model){
    return "home/common/main";
  }

  // 메인페이지 (템플릿 경로 변경 예정)
  @RequestMapping("mainPage")
  public String mainPage(){
    return "home/common/main";
  }

  // 스터디 카페 리스트 페이지
  @RequestMapping("cafeListPage")
  public String cafeListPage() {

      return "psh/cafeListPage";
  }
}
