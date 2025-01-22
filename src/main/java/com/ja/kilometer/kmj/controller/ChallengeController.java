package com.ja.kilometer.kmj.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kdy.dto.UserPointDto;
import com.ja.kilometer.kdy.service.UserService;
import com.ja.kilometer.kmj.service.ChallengeService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("challenge")
public class ChallengeController {
    @Autowired
    private UserService userService;

    @Autowired
    private ChallengeService challengeService;

    @RequestMapping("mainPage")
    public String mainPage(HttpSession session, Model model) {
        UserDto userInfo = (UserDto) session.getAttribute("userInfo");
        model.addAttribute("userInfo", userInfo);

        // 챌린지 목록 가져오기
        List<Map<String, Object>> challengeList = challengeService.getChallengeList(0);
        model.addAttribute("challengeList", challengeList);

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

        if (userInfo != null) {
        UserPointDto userPointDto = userService.getUserPoint(userInfo.getId());
        if (userPointDto != null) {
            model.addAttribute("userPoint", userPointDto);
        }
    }

    return "kmj/ChallengeRegisterPage";
    }
}
