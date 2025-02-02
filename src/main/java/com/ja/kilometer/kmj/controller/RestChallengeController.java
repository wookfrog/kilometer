package com.ja.kilometer.kmj.controller;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ja.kilometer.jwm.dto.RestResponseDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kmj.dto.ChallengeDto;
import com.ja.kilometer.kmj.dto.ChallengeImageDto;
import com.ja.kilometer.kmj.service.ChallengeService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("api/challenge")
public class RestChallengeController {
  @Autowired
  private ChallengeService challengeService;

  @RequestMapping("/getUserIdFromSession")
  public RestResponseDto getUserIdResponse(HttpSession session) {
    RestResponseDto responseDto = new RestResponseDto();

    UserDto userDto = (UserDto) session.getAttribute("userInfo");

    if (userDto == null) {
      responseDto.setResult("fail");
      responseDto.setReason("로그인이 필요합니다.");
      return responseDto;
    }

    responseDto.setResult("success");
    responseDto.add("id", userDto.getId());
    return responseDto;
  }

  // 챌린지 등록
  @PostMapping("/create")
  public RestResponseDto createChallenge(
      @ModelAttribute ChallengeDto challengeDto,
      @RequestParam("challenge_image_url") MultipartFile imageFile,
      HttpSession session) {

    RestResponseDto response = new RestResponseDto();
    RestResponseDto sessionResponse = getUserIdResponse(session);
    if ("fail".equals(sessionResponse.getResult()))
      return sessionResponse;

    // 세션에서 가져온 사용자 ID 설정
    Integer userId = (Integer) sessionResponse.getData().get("id");
    challengeDto.setUser_id(userId);

    if (imageFile.isEmpty()) {
      response.setResult("fail");
      response.setReason("이미지를 업로드해야 합니다.");
      return response;
    }

    // 이미지 저장 경로 설정
    String rootPath = "C:/kilometerImage/";
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd/");
    String todayPath = sdf.format(new Date());
    File uploadFolder = new File(rootPath + todayPath);

    // 폴더 생성
    if (!uploadFolder.exists() && !uploadFolder.mkdirs()) {
      response.setResult("fail");
      response.setReason("폴더 생성에 실패했습니다.");
      return response;
    }

    // 고유 파일명 생성
    String originalFileName = imageFile.getOriginalFilename();
    String uuid = UUID.randomUUID().toString();
    long currentTime = System.currentTimeMillis();
    String fileName = uuid + "_" + currentTime + originalFileName.substring(originalFileName.lastIndexOf("."));

    try {
      imageFile.transferTo(new File(uploadFolder, fileName));
    } catch (Exception e) {
      e.printStackTrace();
      response.setResult("fail");
      response.setReason("이미지 업로드에 실패했습니다.");
      return response;
    }

    // 업로드된 이미지 경로 설정
    String imageUrl = "/images/" + todayPath + fileName;

    ChallengeImageDto challengeImageDto = new ChallengeImageDto();
    challengeImageDto.setChallenge_id(challengeDto.getId());
    challengeImageDto.setChallenge_image_url(imageUrl);

    // 챌린지 생성
    challengeService.insertChallenge(challengeDto, challengeImageDto);
    return response;
  }

  @GetMapping("active-challenges")
  public RestResponseDto getUserAndActiveChallenges(HttpSession session) {
    RestResponseDto responseDto = new RestResponseDto();

    // 세션에서 로그인한 사용자 정보 가져오기
    try {
      RestResponseDto sessionResponse = getUserIdResponse(session);
      if ("fail".equals(sessionResponse.getResult()))
        return sessionResponse;

      Integer user_id = (Integer) sessionResponse.getData().get("id");

      Map<String, Object> result = challengeService.getUserAndActiveChallenges(user_id);

      responseDto.setResult("success");
      responseDto.add("challenges", result);

    } catch (Exception e) {
      responseDto.setResult("fail");
      responseDto.setReason("INTERNAL_SERVER_ERROR");
      responseDto.setMessage("챌린지 정보를 가져오는 중 오류가 발생했습니다.");
    }

    return responseDto;
  }

  @GetMapping("/completed-challenges")
  public RestResponseDto getUserAndCompletedChallenges(HttpSession session) {
    RestResponseDto responseDto = new RestResponseDto();

    // 세션에서 로그인한 사용자 정보 가져오기
    try {
      Integer user_id = (Integer) session.getAttribute("userInfo");
      if (user_id == null) {
        responseDto.setResult("fail");
        responseDto.setReason("SESSION_EXPIRED");
        responseDto.setMessage("로그인 세션이 만료되었습니다.");
        return responseDto;
      }

      Map<String, Object> result = challengeService.getUserAndCompletedChallenges(user_id, user_id);
      responseDto.setResult("success");
      responseDto.add("challenges", result);

    } catch (Exception e) {
      responseDto.setResult("fail");
      responseDto.setReason("INTERNAL_SERVER_ERROR");
      responseDto.setMessage("챌린지 정보를 가져오는 중 오류가 발생했습니다.");
    }

    return responseDto;
  }

  @GetMapping("mainPageCount")
  public RestResponseDto getChallengeCount(HttpSession session,
      @RequestParam(value = "challenge_type", required = false) String challenge_type,
      @RequestParam(value = "orderBy", defaultValue = "id") String orderBy) {

    RestResponseDto response = new RestResponseDto();

    try {
      UserDto userInfo = (UserDto) session.getAttribute("userInfo");
      if (userInfo == null) {
        throw new IllegalStateException("User not logged in");
      }

      int user_id = userInfo.getId();

      // challenge_type null이면 전체
      if (challenge_type == null || challenge_type.trim().isEmpty()) {
        challenge_type = null;
      }

      // 챌린지 데이터 가져오기(정렬 포함)
      Map<String, Object> data = challengeService.getChallengeList(0, challenge_type, user_id, orderBy);
      Integer challengeCount = (Integer) data.get("challengeCount");

      // 성공 응답 작성
      response.setResult("success");
      response.add("challengeCount", challengeCount);
      response.add("data", data);

    } catch (Exception e) {
      // 실패 응답 작성
      response.setResult("fail");
      response.setReason(e.getMessage());
      response.setMessage("Failed to retrieve challenge count");
    }

    return response;
  }

  @GetMapping("resultDetail")
  public RestResponseDto getResultDetail(@RequestParam("challenge_id") int challenge_id,
      @RequestParam("user_id") int user_id) {

    RestResponseDto response = new RestResponseDto();

    try {
      Map<String, Object> resultDetail = challengeService.getResultDetail(challenge_id, user_id);

      response.setResult("success");
      response.add("challengeInfo", resultDetail.get("challengeInfo"));
      response.add("selectParticipantsInfo", resultDetail.get("selectParticipantsInfo"));
      response.add("participantsProgress", resultDetail.get("participantsProgress"));
      response.add("myProgress", resultDetail.get("myProgress"));
      response.add("totalAchievedPoints", resultDetail.get("totalAchievedPoints"));
      response.add("totalFailedPoints", resultDetail.get("totalFailedPoints"));
      response.add("processedDates", resultDetail.get("processedDates")); // 날짜별 출석 시간

    } catch (Exception e) {
      response.setResult("fail");
      response.setReason("INTERNAL_SERVER_ERROR");
      response.setMessage("Failed to fetch challenge result details: " + e.getMessage());
    }

    return response;
  }

  @PostMapping("/cancelAll")
  public RestResponseDto cancelAll(HttpSession session,
      @RequestParam(value = "challenge_id", required = false) Integer challenge_id) {
    RestResponseDto response = new RestResponseDto();

    // challenge_id가 null이면 즉시 오류 처리
    if (challenge_id == null) {
      response.setResult("fail");
      response.setReason("잘못된 요청입니다. (challenge_id가 없습니다)");
      return response;
    }

    // 세션에서 유저 정보 가져오기
    RestResponseDto sessionResponse = getUserIdResponse(session);
    if ("fail".equals(sessionResponse.getResult()))
      return sessionResponse;

    // 세션에서 가져온 사용자 ID 설정
    Integer userId = (Integer) sessionResponse.getData().get("id");

    // 1. 챌린지 정보 가져오기
    ChallengeDto challengeDto = challengeService.findChallengeById(challenge_id);

    // 1-2. 챌린지가 이미 삭제된 경우
    if (challengeDto == null) {
      response.setResult("fail");
      response.setReason("챌린지가 이미 삭제되었습니다.");
      return response;
    }

    // 챌린지 개설자의 취소가 아니면~
    if (challengeDto.getUser_id() != userId) {
      response.setResult("fail");
      response.setReason("챌린지를 취소할 수 없습니다.");
      return response;
    }

    // 챌린지 삭제 처리
    boolean challengeDeleted = challengeService.cancelChallengeByOwner(challenge_id);

    response.setResult("success");
    response.setData(Map.of("challengeDeleted", challengeDeleted));
    return response;
  }

  @PostMapping("/joinChallenge")
  public RestResponseDto joinChallenge(HttpSession session, @RequestParam("challenge_id") int challenge_id) {
    RestResponseDto response = new RestResponseDto();

    RestResponseDto sessionResponse = getUserIdResponse(session);
    if ("fail".equals(sessionResponse.getResult()))
      return sessionResponse;

    Integer userId = (Integer) sessionResponse.getData().get("id");
    String result = challengeService.joinChallenge(challenge_id, userId);

    if ("챌린지 참가되었습니다.".equals(result)) {
      response.setResult("SUCCESS");
    } else {
      response.setResult(result);
    }
    return response;
  }

  @PostMapping("/cancel")
  public RestResponseDto cancel(HttpSession session,
      @RequestParam(value = "challenge_id", required = false) Integer challenge_id) {
    RestResponseDto response = new RestResponseDto();

    // challenge_id가 null이면 즉시 오류 처리
    if (challenge_id == null) {
      response.setResult("fail");
      response.setReason("잘못된 요청입니다. (challenge_id가 없습니다)");
      return response;
    }

    // 세션에서 유저 정보 가져오기
    RestResponseDto sessionResponse = getUserIdResponse(session);
    if ("fail".equals(sessionResponse.getResult()))
      return sessionResponse;

    // 세션에서 가져온 사용자 ID 설정
    Integer userId = (Integer) sessionResponse.getData().get("id");

    ChallengeDto challengeDto = challengeService.findChallengeById(challenge_id);
    if (challengeDto == null) {
      response.setResult("fail");
      response.setReason("챌린지가 존재하지 않습니다다.");
      return response;
    }

    challengeService.cancelPlayer(userId, challenge_id);

    response.setResult("success");
    response.setReason("참가 취소가 완료되었습니다.");
    return response;
  }

  @PostMapping("giveUp")
  public RestResponseDto giveUp(HttpSession session,@RequestParam(value = "challenge_id", required = false) Integer challenge_id){
    RestResponseDto response = new RestResponseDto();

    // challenge_id가 null이면 즉시 오류 처리
    if (challenge_id == null) {
      response.setResult("fail");
      response.setReason("잘못된 요청입니다. (challenge_id가 없습니다)");
      return response;
    }

    // 세션에서 유저 정보 가져오기
    RestResponseDto sessionResponse = getUserIdResponse(session);
    if ("fail".equals(sessionResponse.getResult()))
      return sessionResponse;

    // 세션에서 가져온 사용자 ID 설정
    Integer userId = (Integer) sessionResponse.getData().get("id");

    ChallengeDto challengeDto = challengeService.findChallengeById(challenge_id);
    if (challengeDto == null) {
      response.setResult("fail");
      response.setReason("챌린지가 존재하지 않습니다다.");
      return response;
    }

    challengeService.updatePlayerStatusToQuit(userId, challenge_id);

    response.setResult("success");
    response.setReason("챌린지 포기가 완료되었습니다.");

    return response;
  }
}
