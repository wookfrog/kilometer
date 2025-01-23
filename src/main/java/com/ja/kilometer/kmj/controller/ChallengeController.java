package com.ja.kilometer.kmj.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
    public String mainPage(HttpSession session, Model model,
            @RequestParam(required = false) String challenge_type,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith) {

        UserDto userInfo = (UserDto) session.getAttribute("userInfo");
        model.addAttribute("userInfo", userInfo);

        // 챌린지 데이터와 게시글 수 가져오기
        Map<String, Object> data = challengeService.getChallengeList(0, challenge_type);

        model.addAttribute("challengeList", data.get("challengeList"));
        model.addAttribute("challengeCount", data.get("challengeCount"));

        // AJAX 요청인 경우 HTML 조각 반환
        // 리스트 부분만 반환하는 템플릿
        if ("XMLHttpRequest".equals(requestedWith)) {
            return "kmj/ChallengeMainPage :: challengeListFragment";
        }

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
