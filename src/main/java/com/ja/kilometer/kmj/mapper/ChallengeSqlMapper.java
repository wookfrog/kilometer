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

  public List<ChallengeDto> selectChallenges(@Param("challenge_type") String challenge_type,
      @Param("orderBy") String orderBy);

  public UserDto findByUserId(int id);

  public ChallengeImageDto imageByChallengeId(int challenge_id);

  public List<Map<String, Object>> getAllParticipantCounts();

  // 유저와 관련된 챌린지 정보 가져오기
  public List<Map<String, Object>> getUserChallenges(
      @Param("id") int id,
      @Param("challenge_status") String challenge_status);

  // 대기중/참여중 챌린지 리스트
  public List<Map<String, Object>> getActiveChallenges(int id);

  // 완료된 챌린지 리스트
  public List<Map<String, Object>> getCompletedChallenges(@Param("id") int id, @Param("user_id") int user_id);

  // 챌린지 글 번호 가져오기
  public ChallengeDto findChallengeById(int challenge_id);

  // 특정 챌린지의 참가자 정보 가져오기
  public List<ChallengePlayerDto> findParticipantsByChallengeId(int challenge_id);

  // 사용자 = 참가중인가
  public int isUserParticipating(@Param("challenge_id") int challenge_id, @Param("user_id") int user_id);
  
  // 사용자 = 완료했는가
  public int isUserCompleted(@Param("challenge_id") int challenge_id, @Param("user_id") int user_id);

  // 참가중인 사람들 정보 + nickname
  public List<Map<String, Object>> selectParticipantsInfo(int challenge_id);

  // 챌린지 정보 가져오기
  public Map<String, Object> selectChallengeInfo(int challenge_id);

  // 참가자들 달성률
  public List<Map<String, Object>> calculateParticipantsProgress(int challenge_id);

  // 유저의 달성률
  public Map<String, Object> calculateMyProgress(@Param("user_id") int user_id,
      @Param("challenge_id") int challenge_id);

  // 챌린지 기간 동안의 출석 시간
  public List<Map<String, Object>> getDailyAttendanceLogs(@Param("user_id") int user_id,
      @Param("challenge_id") int challenge_id);

  // 챌린지 기간 동안의 날짜 리스트 생성
  public List<Map<String, Object>> generateChallengeDates(int challenge_id);

  // 참가자 달성률 업데이트
  public void updateParticipantProgress(@Param("user_id") int user_id, @Param("challenge_id") int challenge_id);

  // 진행중으로 챌린지 상태 변경
  public void updateChallengeStatusToActive();

  // 완료로 챌린지 상태 변경
  public void updateChallengeStatusToCompleted();

  // 참가자 상태도 완료로 변경
  public void updatePlayerStatusToCompleted();

  // 챌린지 디데이 계산
  public Integer getChallengeDday(int challenge_id);

  // 챌린지 참여시 포인트 차감
  public void insertUserPointForChallenge(@Param("user_id") int user_id,
      @Param("entry_points") int entry_points);

  // 개설자 참가 취소할 경우 모든 유저 참가비 반환
  public void insertRefundUserPointForAll(int challenge_id);

  // 플레이어 목록 제거
  public void deleteChallengePlayers(int challenge_id);

  // 이미지 제거
  public void deleteChallengeImages(int challenge_id);

  // 챌린지 제거
  public void deleteChallenge(int challenge_id);

  // 챌린지 누적 포인트 증가
  public void updateChallengeTotalPoints(@Param("entry_points") int entry_points,
      @Param("challenge_id") int challenge_id);

  // 유저의 가용포인트 조회
  public int getUserCurrentPoint(int user_id);

  // 참가자 상태 취소로 변경
  public void updatePlayerStatusToCancelled(@Param("user_id") int user_id, @Param("challenge_id") int challenge_id);

  // 사용자 포인트 반환
  public void insertRefundUserPoint(@Param("user_id") int user_id, @Param("challenge_id") int challenge_id);

  // 챌린지 누적 포인트 감소
  public void updateChallengeTotalPointsOnCancel(int challenge_id);

  // 참가자 상태 포기로 변경
  public void updatePlayerStatusToQuit(@Param("user_id") int user_id, @Param("challenge_id") int challenge_id);

  // 최소 인원 미달 사용자 포인트 반환
 public void refundEntryPointsForCancelledChallenges();

  // 최소 인원 미달 참가자정보 삭제
  public void purgeInvalidChallengeEntries();

  // 최소 인원 미달 챌린지이미지 삭제
  public void purgeStaleChallengeImages();

  // 최소 인원 미달 챌린지 삭제
  public void purgeStaleChallenges();

 // 달성률 100미만 참가자의 참가비 총합 +  100% 달성자 1인당 보상 포인트 조회
 public Map<String, Object> getTotalLostEntryPoints(int challenge_id);

 // 달성률 100 참가자수
 public Map<String, Object> getCompletedParticipantsCount(@Param("challenge_id") int challenge_id, @Param("user_id") int user_id);

 // 보상 지급
 public void grantChallengeRewards(@Param("challenge_id") int challenge_id, @Param("entry_points") int entry_points, @Param("reward_points") int reward_points);

 // 유저의 보상 포인트 업데이트
 public void updateParticipantRewardPoints(@Param("challenge_id") int challenge_id, @Param("reward_points") int reward_points);

 // 완료된 챌린지 참가자 조회
 public List<ChallengePlayerDto> getCompletedUsers(int challenge_id); 

 // 보상을 받은 참가자가 있는가
 public int getParticipantRewardPoints(int challenge_id);
}
