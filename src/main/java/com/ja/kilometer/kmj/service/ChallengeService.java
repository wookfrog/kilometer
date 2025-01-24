package com.ja.kilometer.kmj.service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kmj.dto.ChallengeDto;
import com.ja.kilometer.kmj.dto.ChallengeImageDto;
import com.ja.kilometer.kmj.mapper.ChallengeSqlMapper;

@Service
public class ChallengeService {
  @Autowired
  private ChallengeSqlMapper challengeSqlMapper;

  // end_date 시간을 23:59:59로 설정하는 메서드
  private void adjustEndDate(ChallengeDto challengeDto) {
    Date endDate = challengeDto.getEnd_date();
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(endDate);
    calendar.set(Calendar.HOUR_OF_DAY, 23);
    calendar.set(Calendar.MINUTE, 59);
    calendar.set(Calendar.SECOND, 59);
    calendar.set(Calendar.MILLISECOND, 0);
    challengeDto.setEnd_date(calendar.getTime());
  }

  public void insertChallenge(ChallengeDto challengeDto, ChallengeImageDto challengeImageDto) {
    // end_date 시간 설정: 23:59:59로 설정
    adjustEndDate(challengeDto);

    // 1. 챌린지 글 등록
    challengeSqlMapper.insertChallenge(challengeDto);

    // 2. 챌린지 이미지 등록
    challengeImageDto.setChallenge_id(challengeDto.getId());
    challengeSqlMapper.insertChallengeImage(challengeImageDto);

    // 3. 개설자 자동 참가
    challengeSqlMapper.insertChallengePlayer(challengeDto.getId(), challengeDto.getUser_id());
  }

  public Map<String, Object> getChallengeList(int challenge_id, String challenge_type) {
    Map<String, Object> response = new HashMap<>();
    List<Map<String, Object>> result = new ArrayList<>();

    // 전체 챌린지 목록 조회
    List<ChallengeDto> challengeDtoList;
    if (challenge_type == null || challenge_type.trim().isEmpty()) {
      challengeDtoList = challengeSqlMapper.selectChallenges(null); // 전체 목록 가져오기
    } else {
      challengeDtoList = challengeSqlMapper.selectChallenges(challenge_type); // 특정 타입 가져오기
    }

    // 모든 챌린지의 참가자 수 한 번에 가져오기
    List<Map<String, Object>> participantCountsRaw = challengeSqlMapper.getAllParticipantCounts();
    Map<Integer, Integer> participantCounts = new HashMap<>();

    for (Map<String, Object> row : participantCountsRaw) {
      // LONG 타입을 INTEGER로 변환
      Integer count = ((Long) row.get("participant_count")).intValue();
      participantCounts.put((Integer) row.get("challenge_id"), count);
    }

    for (ChallengeDto challengeDto : challengeDtoList) {
      int challengeUserPk = challengeDto.getUser_id();
      UserDto userDto = challengeSqlMapper.findByUserId(challengeUserPk);

      // 챌린지 참가자 수 가져오기
      int participantCount = participantCounts.getOrDefault(challengeDto.getId(), 0);

      ChallengeImageDto challengeImageDto = challengeSqlMapper.imageByChallengeId(challengeDto.getId());

      Map<String, Object> map = new HashMap<>();
      map.put("challengeDto", challengeDto);
      map.put("userDto", userDto);
      map.put("challengeImageDto", challengeImageDto);
      map.put("participantCount", participantCount);

      result.add(map);
    }

    response.put("challengeList", result);
    response.put("challengeCount", challengeDtoList.size());

    return response;
  }
}
