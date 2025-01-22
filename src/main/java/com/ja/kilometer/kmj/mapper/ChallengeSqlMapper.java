package com.ja.kilometer.kmj.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kmj.dto.ChallengeDto;
import com.ja.kilometer.kmj.dto.ChallengeImageDto;
import com.ja.kilometer.kmj.dto.ChallengePlayerDto;

@Mapper
public interface ChallengeSqlMapper {
  public void insertChallenge(ChallengeDto challengeDto);

  public void insertChallengeImage(ChallengeImageDto challengeImageDto);

  public void insertChallengePlayer(@Param("challenge_id") int challenge_id, @Param("user_id") int user_id);

  public List<ChallengeDto> selectChallenges(String challenge_type);

  public UserDto findByUserId(int id);

  public ChallengeImageDto imageByChallengeId(int challenge_id);

  public ChallengePlayerDto challengeByPlayer(int challenge_id);

  public List<Map<String, Object>> getAllParticipantCounts();
}
