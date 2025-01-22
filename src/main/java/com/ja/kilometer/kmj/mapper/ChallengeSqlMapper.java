package com.ja.kilometer.kmj.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.kmj.dto.ChallengeDto;
import com.ja.kilometer.kmj.dto.ChallengeImageDto;

@Mapper
public interface ChallengeSqlMapper {
  public void insertChallenge(ChallengeDto challengeDto);

  public void insertChallengeImage(ChallengeImageDto challengeImageDto);

  public void insertChallengePlayer(int challenge_id, int user_id);
}
