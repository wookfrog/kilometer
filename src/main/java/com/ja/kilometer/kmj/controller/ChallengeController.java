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
            @RequestParam(value = "orderBy", defaultValue = "id") String orderBy,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith) {

        UserDto userInfo = (UserDto) session.getAttribute("userInfo");
        if (userInfo == null) {
            // 세션이 만료된 경우 로그인 페이지로 리다이렉트
            return "redirect:/home/login";
        }

        // 기본값 설정
        if (challenge_type == null || challenge_type.trim().isEmpty()) {
            challenge_type = null;
        }

        // 챌린지 데이터와 게시글 수 가져오기
        Integer user_id = userInfo.getId();
        Map<String, Object> data = challengeService.getChallengeList(0, challenge_type, user_id, orderBy);

        model.addAttribute("userInfo", userInfo);
        model.addAttribute("challengeList", data.get("challengeList"));
        model.addAttribute("challengeCount", data.get("challengeCount"));
        model.addAttribute("userChallengeCount", data.get("userChallengeCount")); // 현재 로그인한 사용자가 참여중인 챌린지 수
        model.addAttribute("selectedOrderBy", orderBy);
    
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

        // 챌린지 상태 업데이트
        challengeService.updateChallengeStatuses();

        // 2. 사용자 id로 리스트 호출
        Integer user_id = userInfo.getId();
        Map<String, Object> inProgressData = challengeService.getUserAndActiveChallenges(user_id);
        Map<String, Object> completedData = challengeService.getUserAndCompletedChallenges(user_id, user_id);
        Map<String, Object> challengeSummary = challengeService.getChallengeSummary(user_id);

        // model 데이터 추가
        model.addAttribute("userInfo", userInfo);
        model.addAttribute("inProgressChallenges", inProgressData.get("userChallenges")); // 유저 관련 챌린지
        model.addAttribute("activeChallenges", inProgressData.get("activeChallenges")); // 대기중/참여중 챌린지
        model.addAttribute("completedChallenges", completedData.get("completedChallenges")); // 완료된 챌린지
        model.addAttribute("totalChallenges", challengeSummary.get("totalChallenges")); // 전체 챌린지 수
        model.addAttribute("successfulChallenges", challengeSummary.get("successfulChallenges")); // 성공 챌린지 수
        model.addAttribute("totalRewardPoints", challengeSummary.get("totalRewardPoints")); // 총 보상 포인트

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
        Map<String, Object> challengeDetails = challengeService.getChallengeDetails(challenge_id, userInfo.getId());

        // 3. 사용자 참가 여부
        boolean isParticipating = challengeService.isUserParticipating(challenge_id, userInfo.getId());

        // 4. 로그인한 사용자가 챌린지 개설자인가
        boolean isOwner = challengeDetails.get("creatorUserId").equals(userInfo.getId());

        model.addAttribute("challengeDto", challengeDetails.get("challengeDto"));
        model.addAttribute("participantCount", challengeDetails.get("participantCount"));
        model.addAttribute("participantList", challengeDetails.get("participantList"));
        model.addAttribute("challengeImageDto", challengeDetails.get("challengeImageDto"));
        model.addAttribute("isParticipating", isParticipating);
        model.addAttribute("d_day", challengeDetails.get("d_day"));
        model.addAttribute("currentPoint", challengeDetails.get("currentPoint"));
        model.addAttribute("isOwner", isOwner);
        
        return "kmj/ChallengeDetailPage";
    }

    @RequestMapping("progress")
    public String progressPage(HttpSession session, Model model, 
            @RequestParam("challenge_id") int challenge_id) {

        UserDto userInfo = (UserDto) session.getAttribute("userInfo");
        if (userInfo == null) {
            return "redirect:/home/login";
        }

        // 사용자 완료 여부
        boolean isUserCompleted = challengeService.isUserCompleted(challenge_id, userInfo.getId());

        Map<String, Object> resultDetail = challengeService.getResultDetail(challenge_id, userInfo.getId());

        model.addAttribute("challengeInfo", resultDetail.get("challengeInfo"));
        model.addAttribute("selectParticipantsInfo", resultDetail.get("selectParticipantsInfo"));
        model.addAttribute("participantsProgress", resultDetail.get("participantsProgress"));
        model.addAttribute("myProgress", resultDetail.get("myProgress"));
        model.addAttribute("totalAchievedPoints", resultDetail.get("totalAchievedPoints")); // 100% 달성자 합계
        model.addAttribute("totalFailedPoints", resultDetail.get("totalFailedPoints")); // 100% 미만 합계
        model.addAttribute("processedDates", resultDetail.get("processedDates")); // 날짜별 출석 시간
        model.addAttribute("isUserCompleted", isUserCompleted);

        return "kmj/ChallengeProgressPage";
    }

    @RequestMapping("summary")
    public String summaryPage(HttpSession session, Model model, @RequestParam("challenge_id") int challenge_id) {
        UserDto userInfo = (UserDto) session.getAttribute("userInfo");
        
        Map<String, Object> resultDetail = challengeService.getResultDetail(challenge_id, userInfo.getId());
        Map<String, Object> summaryData = challengeService.getSummaryData(challenge_id, challenge_id);


        model.addAttribute("challengeDto", resultDetail.get("challengeInfo")); // 챌린지 정보
        model.addAttribute("userInfo", userInfo); // 유저 정보
        model.addAttribute("participantCount", summaryData.get("participantCount")); // 참가자 수
        model.addAttribute("completed_count", summaryData.get("completed_count")); // 달성률 100 참가자 수
        model.addAttribute("incomplete_count", summaryData.get("incomplete_count")); // 달성률 100 참가자 수
        model.addAttribute("user_reward_amount", summaryData.get("user_reward_amount")); // 유저 상금
        model.addAttribute("reward_per_winner", summaryData.get("reward_per_winner")); // 유저 상금

        return "kmj/ChallengeSummaryPage";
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
