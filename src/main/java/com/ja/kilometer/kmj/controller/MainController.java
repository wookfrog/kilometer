package com.ja.kilometer.kmj.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class MainController {

  @RequestMapping("/myPage/event")
  public String event(){
    return "kmj/EventPage";
  }

  @RequestMapping("/myPage/reviewEvent")
  public String reviewEvent(){
    return "kmj/ReviewEvent";
  }

  @RequestMapping("/myPage/help")
  public String help(){
    return "kmj/HelpPage";
  }
}
