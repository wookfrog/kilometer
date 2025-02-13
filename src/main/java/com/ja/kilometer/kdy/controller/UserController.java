package com.ja.kilometer.kdy.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kdy.service.UserService;
import com.ja.kilometer.psh.service.AdminService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("user")
public class UserController {

  @Autowired
  private UserService userService;

  @Autowired
  private AdminService adminService;
  
  @RequestMapping("registerPage")
  public String userRegisterPage(HttpSession session, Model model){
    // 이메일 값
    String email = (String)session.getAttribute("email");
    model.addAttribute("email", email);
    return "kdy/registerPage";
  }
  
  @RequestMapping("userRegisterProcess")
  public String userRegisterProcess(UserDto userDto){

    userService.registerUserInfo(userDto);

    return "redirect:/user/registerComplatePage";
  }

  @RequestMapping("registerComplatePage")
  public String registerComplatePage(){

    return "kdy/registerComplatePage";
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

  // 스터디 카페 상세 페이지
  @RequestMapping("viewCafeDetailPage/{id}")
  public String viewCafeDetailPage(@PathVariable("id") int id, Model model) {
      Map<String, Object> cafe_info = adminService.getCafeAndAdminInfo(id);
      model.addAttribute("cafe_info", cafe_info);
      return "psh/viewCafeDetailPage";
  }

  // 리뷰 전체보기 페이지
  @RequestMapping("allReviewsPage")
  public String allReviewsPage() {
    return "psh/allReviewsPage";
  }
  
  @RequestMapping("pointAndLevelPage")
  public String pointAndLevelPage(){
    return "kdy/showPointPage";
  }
}
