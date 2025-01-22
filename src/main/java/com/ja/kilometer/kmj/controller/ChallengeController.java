package com.ja.kilometer.kmj.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kdy.dto.UserPointDto;
import com.ja.kilometer.kdy.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("challenge")
public class ChallengeController {
    @Autowired
    private UserService userService;

    @RequestMapping("mainPage")
    public String mainPage(HttpSession session, Model model) {
        UserDto userInfo = (UserDto) session.getAttribute("userInfo");
        model.addAttribute("userInfo", userInfo);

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

    @RequestMapping("create")
    public String registerPage(HttpSession session, Model model) {
        UserDto userInfo = (UserDto) session.getAttribute("userInfo");

        System.out.println("userInfo.getId(): " + userInfo.getId());

        if (userInfo != null) {
            UserPointDto userPointDto = userService.getUserPoint(userInfo.getId());
            if (userPointDto == null) {
                System.out.println("userPointDto가 null입니다!!!!!!");
            } else {
                model.addAttribute("userPoint", userPointDto);
            }
        }

        return "kmj/ChallengeRegisterPage";
    }
}
