package com.ja.kilometer.kmj.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("challenge")
public class ChallengeController {

    @RequestMapping("mainPage")
    public String mainPage() {
        return "kmj/ChallengeMainPage";
    }

    @RequestMapping("myPage")
    public String myPage() {
        return "kmj/MyChallengePage";
    }
}
