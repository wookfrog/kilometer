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

    @RequestMapping("detailPage")
    public String detailPage() {
        return "kmj/ChallengeDetailPage";
    }

    @RequestMapping("playerList")
    public String playerList() {
        return "kmj/PlayerListPage";
    }

    @RequestMapping("resultDetailPage")
    public String resultDetailPage() {
        return "kmj/ChallengeResultDetailPage";
    }

    @RequestMapping("resultPage")
    public String resultPage() {
        return "kmj/ChallengeResultPage";
    }

    @RequestMapping("registerPage")
    public String registerPage() {
        return "kmj/ChallengeRegisterPage";
    }
}
