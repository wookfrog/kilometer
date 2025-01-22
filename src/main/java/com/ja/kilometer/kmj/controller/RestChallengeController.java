package com.ja.kilometer.kmj.controller;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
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
  public RestResponseDto getUserIdFromSession(HttpSession session) {
    RestResponseDto responseDto = new RestResponseDto();
    responseDto.setResult("success");

    UserDto userDto = (UserDto) session.getAttribute("userInfo");

    if (userDto == null) {
      responseDto.setResult("fail");
      responseDto.setReason("로그인이 필요합니다.");
    } else {
      responseDto.add("id", userDto.getId());
    }
    return responseDto;
  }

  // 챌린지 등록
  @PostMapping("/create")
  public RestResponseDto createChallenge(
      @ModelAttribute ChallengeDto challengeDto,
      @RequestParam("challenge_image_url") MultipartFile imageFile,
      HttpSession session) {

    RestResponseDto response = new RestResponseDto();
    RestResponseDto sessionResponse = getUserIdFromSession(session);

    if ("fail".equals(sessionResponse.getResult())) {
      response.setResult("fail");
      response.setReason(sessionResponse.getReason()); // 로그인 필요 메시지 반환
      return response;
    }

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

}
