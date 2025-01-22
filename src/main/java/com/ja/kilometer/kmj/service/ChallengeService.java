package com.ja.kilometer.kmj.service;

import java.util.Calendar;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
