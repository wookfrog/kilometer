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
            @RequestParam(value = "challenge_type",required = false) String challenge_type,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith) {

        UserDto userInfo = (UserDto) session.getAttribute("userInfo");

        if (userInfo == null) {
            // 세션이 만료된 경우 로그인 페이지로 리다이렉트
            return "redirect:/home/login";
        }

        // 챌린지 데이터와 게시글 수 가져오기
        Map<String, Object> data = challengeService.getChallengeList(0, challenge_type);

        model.addAttribute("userInfo", userInfo);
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
    public String myPage(HttpSession session, Model model) {
        // 1. 세션에서 로그인 사용자 정보 가져오기
        UserDto userInfo = (UserDto) session.getAttribute("userInfo");

        if (userInfo == null) {
            // 세션이 만료된 경우 로그인 페이지로 리다이렉트
            return "redirect:/home/login";
        }

        // 2. 사용자 id로 리스트 호출
        Integer user_id = userInfo.getId();
        Map<String, Object> inProgressData = challengeService.getUserAndActiveChallenges(user_id);
        Map<String, Object> completedData = challengeService.getUserAndCompletedChallenges(user_id, user_id);
        Map<String, Object> challengeSummary = challengeService.getChallengeSummary(user_id);

        // 3. model 데이터 추가
        model.addAttribute("userInfo", userInfo);
        model.addAttribute("inProgressChallenges", inProgressData.get("userChallenges"));
        model.addAttribute("activeChallenges", inProgressData.get("activeChallenges"));
        model.addAttribute("completedChallenges", completedData.get("completedChallenges"));
        model.addAttribute("totalChallenges", challengeSummary.get("totalChallenges"));
        model.addAttribute("successfulChallenges", challengeSummary.get("successfulChallenges"));
        model.addAttribute("totalRewardPoints", challengeSummary.get("totalRewardPoints"));

        return "kmj/MyChallengePage";
    }

    @RequestMapping("detailPage")
    public String detailPage(Model model, HttpSession session,
            @RequestParam("challenge_id") int challenge_id) {

        // 1. 세션에서 로그인 사용자 정보 가져오기
        UserDto userInfo = (UserDto) session.getAttribute("userInfo");
        if (userInfo == null) {
            // 세션이 만료된 경우 로그인 페이지로 리다이렉트
            return "redirect:/home/login";
        }

        // 2. 글 상세정보, 참가자 수, 참가자 정보 가져오기
        Map<String, Object> challengeDetails = challengeService.getChallengeDetails(challenge_id);

        // 3. 사용자 참가 여부
        boolean isParticipating = challengeService.isUserParticipating(challenge_id, userInfo.getId());

        model.addAttribute("challengeDto", challengeDetails.get("challengeDto"));
        model.addAttribute("participantCount", challengeDetails.get("participantCount"));
        model.addAttribute("participantList", challengeDetails.get("participantList"));
        model.addAttribute("challengeImageDto", challengeDetails.get("challengeImageDto"));
        model.addAttribute("isParticipating", isParticipating);
        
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
