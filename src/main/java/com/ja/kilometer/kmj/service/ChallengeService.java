package com.ja.kilometer.kmj.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kmj.dto.ChallengeDto;
import com.ja.kilometer.kmj.dto.ChallengeImageDto;
import com.ja.kilometer.kmj.mapper.ChallengeSqlMapper;
import com.ja.kilometer.kmj.dto.ChallengePlayerDto;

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

  // 챌린지 상태 변경 업데이트
  @Transactional
  public void updateChallengeStatuses() {
    challengeSqlMapper.updateChallengeStatusToActive();
    challengeSqlMapper.updateChallengeStatusToCompleted();
    challengeSqlMapper.updatePlayerStatusToCompleted();
  }

  // 챌린지 글 번호 바로 가져오기
  public ChallengeDto findChallengeById(int challenge_id) {
    return challengeSqlMapper.findChallengeById(challenge_id);
  }

  public void insertChallenge(ChallengeDto challengeDto, ChallengeImageDto challengeImageDto) {
    // end_date 시간 설정: 23:59:59로 설정
    adjustEndDate(challengeDto);

    // 1. 챌린지 글 등록
    challengeSqlMapper.insertChallenge(challengeDto);

    // 2. 챌린지 이미지 등록
    challengeImageDto.setChallenge_id(challengeDto.getId());
    challengeSqlMapper.insertChallengeImage(challengeImageDto);

    // 4. 개설자 자동 참가
    challengeSqlMapper.insertChallengePlayer(challengeDto.getId(), challengeDto.getUser_id());

    // 3. 개설자 entry_points 가져오기
    int entryPoints = challengeDto.getEntry_points();

    // 5. 포인트 차감 기록 추가
    challengeSqlMapper.insertUserPointForChallenge(challengeDto.getUser_id(), entryPoints);

  }

  public Map<String, Object> getChallengeList(int challenge_id, String challenge_type, int user_id, String orderBy) {
    Map<String, Object> response = new HashMap<>();
    List<Map<String, Object>> result = new ArrayList<>();

    // 챌린지 상태 변경
    updateChallengeStatuses();

    // 최소 인원 미달 챌린지 폭파
    dropEmptyChallenge();

    // 전체 챌린지 목록 조회
    List<ChallengeDto> challengeDtoList = challengeSqlMapper.selectChallenges(challenge_type, orderBy);

    // 모든 챌린지의 참가자 수 한 번에 가져오기
    List<Map<String, Object>> participantCountsRaw = challengeSqlMapper.getAllParticipantCounts();
    Map<Integer, Integer> participantCounts = new HashMap<>();

    for (Map<String, Object> row : participantCountsRaw) {
      // INTEGER로 변환
      Integer count = ((Number) row.get("participant_count")).intValue();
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

    // 현재 로그인한 사용자가 참여중인 챌린지 수 가져오기
    int userChallengeCount = challengeSqlMapper.getUserChallenges(user_id, "진행중").size();

    response.put("challengeList", result);
    response.put("challengeCount", challengeDtoList.size());
    response.put("userChallengeCount", userChallengeCount);

    return response;
  }

  // myPage -> 유저 관련 챌린지 정보 + 대기중/참가중
  public Map<String, Object> getUserAndActiveChallenges(int user_id) {

    Map<String, Object> response = new HashMap<>();

    // 1. 유저와 관련된 모든 챌린지 정보
    List<Map<String, Object>> userChallenges = challengeSqlMapper.getUserChallenges(user_id, null);

    // 2. 대기중/참여중 챌린지 리스트
    List<Map<String, Object>> activeChallenges = challengeSqlMapper.getActiveChallenges(user_id);

    // 3. 상태별 URL 추가
    for (Map<String, Object> challenge : activeChallenges) {
      String challengeStatus = (String) challenge.get("challenge_status");
      int challenge_id = (int) challenge.get("id");

      if ("대기중".equals(challengeStatus)) {
        challenge.put("detailUrl", "/challenge/detailPage?challenge_id=" + challenge_id);
      } else if ("진행중".equals(challengeStatus)) {
        challenge.put("detailUrl", "/challenge/progress?challenge_id=" + challenge_id);
      }
    }

    // 결과 합치기
    response.put("userChallenges", userChallenges);
    response.put("activeChallenges", activeChallenges);

    return response;
  }

  // myPage -> 유저 관련 챌린지 정보 + 완료
  public Map<String, Object> getUserAndCompletedChallenges(int id, int user_id) {

    Map<String, Object> response = new HashMap<>();

    // 1. 유저와 관련된 모든 챌린지 정보
    List<Map<String, Object>> userChallenges = challengeSqlMapper.getUserChallenges(id, null);

    // 2. 완료된 챌린지 리스트
    List<Map<String, Object>> completedChallenges = challengeSqlMapper.getCompletedChallenges(id, user_id);

    // 3. 보상 지급 로직
    for (Map<String, Object> challenge : completedChallenges) {
      int challenge_id = (int) challenge.get("id");

      // 3-1. 챌린지 기본 정보 가져오기 (entry_points 확인)
      ChallengeDto challengeDto = challengeSqlMapper.findChallengeById(challenge_id);
      int entryPoints = challengeDto.getEntry_points(); // 참가비(entry_points)

      // 3-2. 참가자들의 달성률 가져오기
      List<Map<String, Object>> participantsProgress = challengeSqlMapper.calculateParticipantsProgress(challenge_id);

      // 3-3. 100% 달성자 및 미달성자 구분
      int totalFailedPoints = 0; // 100% 미만 유저들의 entry_points 합계
      int completedCount = 0; // 100% 달성자 수

      for (Map<String, Object> participant : participantsProgress) {
        BigDecimal successRate = new BigDecimal(participant.get("total_success_rate").toString());
        String playerStatus = participant.get("player_status") != null ? participant.get("player_status").toString()
            : "";
        int userEntryPoints = (int) participant.get("entry_points");

        if (successRate.compareTo(new BigDecimal("99.9")) >= 0 && "완료".equals(playerStatus)) {
          completedCount++;
        } else {
          totalFailedPoints += userEntryPoints; // 100% 미만 유저들의 entry_points 합계
        }
      }

      // 3-4. 100% 달성자가 있을 경우만 보상 지급
      if (completedCount > 0) {
        // 이미 지급된 보상인지 체크
        Integer existingReward = challengeSqlMapper.getParticipantRewardPoints(challenge_id);
        if (existingReward != null && existingReward > 0) {
          continue;
        }

        int rewardPerWinner = totalFailedPoints / completedCount; // 실패한 참가자들의 포인트를 100% 달성자들에게 분배
        challengeSqlMapper.grantChallengeRewards(challenge_id, entryPoints, rewardPerWinner);
        challengeSqlMapper.updateParticipantRewardPoints(challenge_id, rewardPerWinner);
      }
    }

    // 4. 상태별 URL 추가 (모든 완료된 챌린지는 동일한 URL 패턴 사용)
    for (Map<String, Object> challenge : completedChallenges) {
      int challenge_id = (int) challenge.get("id");
      challenge.put("detailUrl", "/challenge/progress?challenge_id=" + challenge_id);
    }

    // 결과 병합
    response.put("userChallenges", userChallenges);
    response.put("completedChallenges", completedChallenges);

    return response;
  }

  // 챌린지 수 카운팅
  public Map<String, Object> getChallengeSummary(int id) {
    // 모든 참여 챌린지 가져오기
    List<Map<String, Object>> userChallenges = challengeSqlMapper.getUserChallenges(id, null);

    // 총 참여 챌린지 개수
    int totalChallenges = userChallenges.size();

    // 성공한 챌린지 개수
    int successfulChallenges = (int) userChallenges.stream()
        .filter(challenge -> challenge.get("progress") != null && (double) challenge.get("progress") == 100.0)
        .count();

    // 총 보상 포인트 합산
    int totalRewardPoints = userChallenges.stream()
        .filter(challenge -> challenge.get("reward_points") != null)
        .mapToInt(challenge -> (int) challenge.get("reward_points"))
        .sum();
    ;

    Map<String, Object> summary = new HashMap<>();
    summary.put("totalChallenges", totalChallenges);
    summary.put("successfulChallenges", successfulChallenges);
    summary.put("totalRewardPoints", totalRewardPoints);

    return summary;
  }

  // 글 상세보기
  public Map<String, Object> getChallengeDetails(int challenge_id, int user_id) {
    Map<String, Object> result = new HashMap<>();

    // 챌린지 정보 가져오기
    ChallengeDto challengeDto = challengeSqlMapper.findChallengeById(challenge_id);
    int creatorUserId = challengeDto.getUser_id(); //개설자 user_id 가져오기

    // 디데이 가져오기
    Integer d_day = challengeSqlMapper.getChallengeDday(challenge_id);
    if (d_day == null) {
      d_day = 0; // 기본값 설정
    }

    // 참가자 수
    List<Map<String, Object>> participantCounts = challengeSqlMapper.getAllParticipantCounts();
    int participantCount = participantCounts.stream()
        .filter(count -> ((Number) count.get("challenge_id")).intValue() == challenge_id) // Long -> int 변환
        .map(count -> ((Number) count.get("participant_count")).intValue()) // Long -> int 변환
        .findFirst()
        .orElse(0);

    // 참가자 정보
    List<ChallengePlayerDto> participantList = challengeSqlMapper.findParticipantsByChallengeId(challenge_id);
    List<Map<String, Object>> participantDetails = participantList.stream()
        .map(participant -> {
          UserDto userDto = challengeSqlMapper.findByUserId(participant.getUser_id());
          Map<String, Object> participantDetail = new HashMap<>();
          participantDetail.put("nickname", userDto.getNickname());
          participantDetail.put("player_status", participant.getPlayer_status());
          participantDetail.put("isCreator", participant.getUser_id() == creatorUserId);
          return participantDetail;
        })
        .collect(Collectors.toList());

    // 이미지 정보
    ChallengeImageDto challengeImageDto = challengeSqlMapper.imageByChallengeId(challenge_id);

    // 유저의 가용 포인트
    int currentPoint = challengeSqlMapper.getUserCurrentPoint(user_id);

    result.put("challengeDto", challengeDto);
    result.put("participantCount", participantCount);
    result.put("participantList", participantDetails);
    result.put("challengeImageDto", challengeImageDto);
    result.put("d_day", d_day);
    result.put("currentPoint", currentPoint);
    result.put("creatorUserId", creatorUserId);

    return result;
  }

  // 챌린지 참가
  public String joinChallenge(int challenge_id, int user_id) {

    // 유저의 가용포인트
    int currentPoint = challengeSqlMapper.getUserCurrentPoint(user_id);

    // 챌린지 정보 가져오기
    ChallengeDto challengeDto = challengeSqlMapper.findChallengeById(challenge_id);
    if (challengeDto == null) {
      return "존재하지 않는 챌린지입니다.";
    }

    // 이미 참가한 유저인가
    int isParticipating = challengeSqlMapper.isUserParticipating(challenge_id, user_id);
    if (isParticipating > 0) {
      return "이미 참가중인 챌린지입니다.";
    }

    int entryPoints = challengeDto.getEntry_points(); // 참가 포인트 가져오기

    // 가용 포인트 부족하면 참가 불가
    if (currentPoint < entryPoints) {
      return "포인트가 부족합니다.";
    }

    challengeSqlMapper.insertChallengePlayer(challenge_id, user_id); // 참가자 추가
    challengeSqlMapper.insertUserPointForChallenge(user_id, entryPoints); // 참여시 포인트 차감
    challengeSqlMapper.updateChallengeTotalPoints(entryPoints, challenge_id); // 챌린지 누적 포인트 증가

    return "챌린지 참가되었습니다.";
  }

  // 사용자 = 참가중인가
  public boolean isUserParticipating(int challenge_id, int user_id) {
    return challengeSqlMapper.isUserParticipating(challenge_id, user_id) > 0;
  }

  // 사용자 = 완료했는가
  public boolean isUserCompleted(int challenge_id, int user_id) {
    return challengeSqlMapper.isUserCompleted(challenge_id, user_id) > 0;
  }

  public Map<String, Object> getResultDetail(int challenge_id, int user_id) {
    Map<String, Object> result = new HashMap<>();

    // 1. 챌린지 정보 가져오기
    Map<String, Object> challengeInfo = challengeSqlMapper.selectChallengeInfo(challenge_id);

    // 2. 참가중인 사람들 정보 가져오기
    List<Map<String, Object>> selectParticipantsInfo = challengeSqlMapper.selectParticipantsInfo(challenge_id);

    // 추가 - 챌린지 기간 동안의 날짜 리스트 생성
    List<Map<String, Object>> challengeDates = challengeSqlMapper.generateChallengeDates(challenge_id);

    // 추가 - 출석 시간 데이터 가져오기
    List<Map<String, Object>> dailyAttendanceLogs = challengeSqlMapper.getDailyAttendanceLogs(user_id, challenge_id);

    // 추가 - 날짜별 출석시간 매핑
    Map<String, Double> attendanceMap = new HashMap<>();
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // 날짜 형식 변환을 위한 SimpleDateFormat

    for (Map<String, Object> attendance : dailyAttendanceLogs) {
      Date date = (Date) attendance.get("attendance_date"); // 날짜 가져오기
      String formattedDate = sdf.format(date); // 날짜를 "yyyy-MM-dd" 형식으로 변환

      Double duration = attendance.get("total_duration") != null
          ? (Double) attendance.get("total_duration")
          : 0.0; // 출석 시간 가져오기
      attendanceMap.put(formattedDate, duration); // 날짜 형식을 사용하여 map에 저장
    }

    // 추가 - 날짜별 출석 시간 처리(기본 0)
    List<Map<String, Object>> processedDates = new ArrayList<>();
    List<Double> dailySuccessRates = new ArrayList<>(); // 하루 단위 성공률 리스트

    for (Map<String, Object> challengeDate : challengeDates) {
      Date date = (Date) challengeDate.get("challenge_date");
      String formattedDate = sdf.format(date); // 날짜를 "yyyy-MM-dd" 형식으로 변환

      Double duration = attendanceMap.getOrDefault(formattedDate, 0.0); // 날짜에 대한 출석 시간
      
      // 목표 시간 가져오기
      Object dailyTargetObj = challengeInfo.get("daily_target_hours");
      double dailyTarget = (dailyTargetObj instanceof Number) ? ((Number) dailyTargetObj).doubleValue() : 0.0;

      // 하루 성공률 계산
      double successRate = (dailyTarget > 0) ? (duration / dailyTarget) * 100 : 0.0;
      dailySuccessRates.add(successRate);

      // 날짜별 출석 데이터 저장
      Map<String, Object> dateInfo = new HashMap<>();
      dateInfo.put("challenge_date", formattedDate);
      dateInfo.put("total_duration", duration);
      dateInfo.put("success_rate", successRate);
      processedDates.add(dateInfo);
    }

    // 3. 참가자들 달성률 가져오기
    List<Map<String, Object>> participantsProgressRaw = challengeSqlMapper.calculateParticipantsProgress(challenge_id);
    List<Map<String, Object>> participantsProgress = participantsProgressRaw.stream()
        .map(participant -> {
          Map<String, Object> processed = new HashMap<>();
          processed.put("user_id", ((Number) participant.get("user_id")).intValue()); // user_id를 int로 변환
          processed.put("total_days", ((Number) participant.get("total_days")).intValue()); // total_days를 int로 변환
          processed.put("successful_days_count", ((Number) participant.get("successful_days_count")).intValue()); // 성공 일수를 int로 변환
          processed.put("total_success_rate", ((Number) participant.get("total_success_rate")).doubleValue()); // 성공률을 double로 변환
          processed.put("entry_points", ((Number) participant.get("entry_points")).intValue()); // entry_points를 int로 변환
          return processed;
        })
        .toList();

    // 3-1. 100% 달성자 참가포인트 합계 계산
    int totalAchievedPoints = participantsProgress.stream()
        .filter(participant -> {
          BigDecimal successRate = new BigDecimal(participant.get("total_success_rate").toString());
          String playerStatus = participant.get("player_status") != null ? participant.get("player_status").toString()
              : "";
          return successRate.compareTo(new BigDecimal("99.9")) >= 0 && !"취소".equals(playerStatus); // 99.9 이상이면 100%로 간주
        })
        .mapToInt(participant -> (int) participant.get("entry_points")) // entry_points 합산
        .sum();

    // 3-2. 100% 미만 참가자 entry_points 합계 계산
    int totalFailedPoints = participantsProgress.stream()
        .filter(participant -> {
          BigDecimal successRate = new BigDecimal(participant.get("total_success_rate").toString());
          String playerStatus = participant.get("player_status") != null ? participant.get("player_status").toString()
              : "";
          return successRate.compareTo(new BigDecimal("99.9")) < 0 || "포기".equals(playerStatus); // 99.9 미만이면 100% 미만으로 간주
        })
        .mapToInt(participant -> (int) participant.get("entry_points")) // entry_points 합산
        .sum();

    // 유저 달성률 업데이트
    challengeSqlMapper.updateParticipantProgress(user_id, challenge_id);

    // 4. 유저의 달성률
    Map<String, Object> myProgressRaw = challengeSqlMapper.calculateMyProgress(user_id, challenge_id);
    Map<String, Object> myProgress = new HashMap<>();
    if (myProgressRaw != null) {
      myProgress.put("user_id", ((Number) myProgressRaw.get("user_id")).intValue()); // user_id 변환
      myProgress.put("total_days", ((Number) myProgressRaw.get("total_days")).intValue()); // total_days 변환
      myProgress.put("successful_days_count", ((Number) myProgressRaw.get("successful_days_count")).intValue()); // 성공 일수 변환
      myProgress.put("total_success_rate", ((Number) myProgressRaw.get("total_success_rate")).doubleValue()); // 성공률 변환
      myProgress.put("daily_success_rates", dailySuccessRates);
      double totalTime = myProgressRaw.get("total_time") != null
          ? ((Number) myProgressRaw.get("total_time")).doubleValue()
          : 0.0;

      myProgress.put("total_time", totalTime); // 변환된 값 저장
    }

    result.put("challengeInfo", challengeInfo); // 챌린지 기본 정보
    result.put("selectParticipantsInfo", selectParticipantsInfo); // 참가중인 사람들 정보
    result.put("participantsProgress", participantsProgress); // 참가자 달성률
    result.put("myProgress", myProgress); // 내 달성률
    result.put("processedDates", processedDates); // 날짜별 출석 시간
    result.put("totalAchievedPoints", totalAchievedPoints); // 100% 달성자 entry_points 합계
    result.put("totalFailedPoints", totalFailedPoints); // 100% 미만 entry_points 합계

    return result;
  }

  // 개설자가 챌린지 참가 취소(= 챌린지 삭제)
  public boolean cancelChallengeByOwner(int challenge_id) {

    // 삭제 전, 챌린지가 존재하는지 확인
    ChallengeDto challengeDto = challengeSqlMapper.findChallengeById(challenge_id);
    if (challengeDto == null) {
      return false; // 챌린지가 이미 삭제된 경우 false 반환
    }

    // 개설자&참가자 전원 포인트 반환
    challengeSqlMapper.insertRefundUserPointForAll(challenge_id);

    // 챌린지 관련 데이터 삭제
    challengeSqlMapper.deleteChallengePlayers(challenge_id);
    challengeSqlMapper.deleteChallengeImages(challenge_id);
    challengeSqlMapper.deleteChallenge(challenge_id);

    return true;
  }

  // 참가자가 챌린지 참가 취소
  public void cancelPlayer(int user_id, int challenge_id) {
    challengeSqlMapper.updatePlayerStatusToCancelled(user_id, challenge_id);
    challengeSqlMapper.insertRefundUserPoint(user_id, challenge_id);
    challengeSqlMapper.updateChallengeTotalPointsOnCancel(challenge_id);
  }

  // 참가자가 챌린지 포기
  public void updatePlayerStatusToQuit(int user_id, int challenge_id){
    challengeSqlMapper.updatePlayerStatusToQuit(user_id, challenge_id);
  }

  // 최소 인원 미달 시 챌린지 폭파
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void dropEmptyChallenge(){
    challengeSqlMapper.refundEntryPointsForCancelledChallenges();
    challengeSqlMapper.purgeInvalidChallengeEntries();
    challengeSqlMapper.purgeStaleChallengeImages();
    challengeSqlMapper.purgeStaleChallenges();
  }

  // 결과 페이지 출력
  public Map<String, Object> getSummaryData(int challenge_id, int user_id){
    Map<String, Object> result = new HashMap<>();

    // 참가자 수
    List<Map<String, Object>> participantCounts = challengeSqlMapper.getAllParticipantCounts();
    int participantCount = participantCounts.stream()
        .filter(count -> ((Number) count.get("challenge_id")).intValue() == challenge_id) // Long -> int 변환
        .map(count -> ((Number) count.get("participant_count")).intValue()) // Long -> int 변환
        .findFirst()
        .orElse(0);
    
    // 달성률에 따른 참가자수
    Map<String, Object> completedData = challengeSqlMapper.getCompletedParticipantsCount(challenge_id, user_id);
    int completedCount  = ((Number) completedData.get("completed_count")).intValue();
    int incompleteCount = ((Number) completedData.get("incomplete_count")).intValue();
    
    // 100 달성자 1명당 보상
    Map<String, Object> completedPlayer = challengeSqlMapper.getTotalLostEntryPoints(challenge_id);
    // 정수 변환
    int rewardPerWinner = new BigDecimal(completedPlayer.get("reward_per_winner").toString())
      .setScale(0, RoundingMode.DOWN) // 소수점 버림
      .intValue();

    result.put("participantCount", participantCount); //참가자 수
    result.put("completed_count", completedCount); // 달성률 100 참가자 수
    result.put("incomplete_count", incompleteCount); // 미달성 참가자 수
    result.put("user_reward_amount", completedData.get("user_reward_amount")); //유저 상금
    result.put("reward_per_winner", rewardPerWinner); //1인당 상금
  
    return result;
  }

}
