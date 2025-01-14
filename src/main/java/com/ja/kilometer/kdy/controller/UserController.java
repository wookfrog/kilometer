package com.ja.kilometer.kdy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.kdy.service.UserService;

@Controller
@RequestMapping("user")
public class UserController {

  @Autowired
  private UserService userService;
  
  @RequestMapping("registerPage")
  public String userRegisterPage(){
    return "kdy/registerPage";
  }
}
