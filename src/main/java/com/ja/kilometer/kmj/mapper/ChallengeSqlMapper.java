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

  public List<Map<String, Object>> getAllParticipantCounts();

  // 유저와 관련된 챌린지 정보 가져오기
  public List<Map<String, Object>> getUserChallenges(
      @Param("id") int id,
      @Param("challenge_status") String challenge_status
  );

  // 대기중/참여중 챌린지 리스트
  public List<Map<String, Object>> getActiveChallenges(int id);

  // 완료된 챌린지 리스트
  public List<Map<String, Object>> getCompletedChallenges(@Param("id") int id, @Param("user_id") int user_id);

  // 챌린지 글 번호 가져오기
  public ChallengeDto findChallengeById(int challenge_id);

  // 특정 챌린지의 참가자 정보 가져오기
  public List<ChallengePlayerDto> findParticipantsByChallengeId(int challenge_id);

  // 사용자 = 챌린지 참가 여부
  public int isUserParticipating(@Param("challenge_id") int challenge_id, @Param("user_id") int user_id);

}
