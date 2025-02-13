package com.ja.kilometer.home.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.kdy.dto.AttendanceLogDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kdy.dto.UserPointDto;
import com.ja.kilometer.lhr.dto.KiloTalkCommentDto;
import com.ja.kilometer.lhr.dto.KiloTalkLikeDto;
import com.ja.kilometer.lhr.dto.UserKiloTalkDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;

@Mapper
public interface HomeMapper {
    UserDto findById(int id);
    UserDto findByEmailUser(String email);
    ParentUserDto findByEmailParent(String email);
    // 결제 내역을 조회하면서 유효한 스터디 카페 정보를 가져오는 쿼리
    List<StudyCafeDto> findValidStudyCafesByUserId(int userId);
    // 아이디로 스터디 카페 정보 가져오기
    StudyCafeDto getCafeInfo(int studyCafeId);

    // 닉네임 중복 유무
    int isNickname(String nickname);
    void updateNickname(@Param("userId") int userId, @Param("nickname")String nickname);
    // 레벨 업데이트
    void updateLevel(@Param("userId") int userId, @Param("level")int level);
    // 포인트 추가
    void createPoint(UserPointDto userPointDto);

     // 체크인 
    void registerCheckIn(@Param("userId")int userId, @Param("studyCafeId")int studyCafeId);
    // 체크인 유무 확인
    AttendanceLogDto ischeckIn(int userId);
    // 체크아웃 업데이트
    int exitTimeUpdate(@Param("attendanceId")int attendanceId, @Param("exitTime")double exitTime);
    // 누적 공부시간 업데이트
    void totalTimeUpdate(@Param("userId")int userId, @Param("exitTime")double exitTime);
    
    // 어제 나의 공부 시간
    Double getYesterdayStudyTime(int userId);
    // 이번주 나의 공부시간 
    Double getThisWeekStudyTime(int userId);
    // 이번달 나의 출석일
    Integer getAttendanceDatesThisMonth(int userId);
    // 지난주 나의 평균 공부시간
    Double getAverageStudyTimeLastWeek(int userId);

    // 체크인 기록 리스트
    List<AttendanceLogDto> getCheckinList(int userId);
    // 포인트 가져오기(현재포인트, 누적포인트) 
    UserPointDto getPointByUserId(int userId);
    // 포인트 기록 리스트
    List<UserPointDto> getPointListUserId(int userId);

    // 킬로토크 생성
    int createKiloTalk(UserKiloTalkDto kiloTalk);
    // 킬로토크 리스트
    List<UserKiloTalkDto> getKiloTalkList();
    // 내 킬로토크 리스트
    List<UserKiloTalkDto> getKiloTalkListUserId(int userId);
    // 내 댓글 단 킬로토크 리스트
    List<UserKiloTalkDto> getMyCommentKiloTalkList(int userId);
    // 킬로토크 상세 페이지
    UserKiloTalkDto getKiloTalkDetail(int id);
    int commentCount(int id);
    // 킬로토그 삭제 
    int removekiloTalk(int id);
    // 조회수 증가
    void addReadCount(int id);
    
    // 댓글 생성
    int createComment(KiloTalkCommentDto comment);
    // 댓글 리스트
    List<KiloTalkCommentDto> getCommentList(int id);
    // 댓글 삭제
    void removeComment(int id);

    // 좋아요 메소드
    int createKiloTalkLike(KiloTalkLikeDto kiloTalkLike);
    int updateKiloTalkLike(KiloTalkLikeDto kiloTalkLike);
    int deleteKiloTalkLike(KiloTalkLikeDto kiloTalkLike);
    KiloTalkLikeDto getKiloTalkIsLike(KiloTalkLikeDto kiloTalkLike);
    Map<String, Integer> getKiloTalkLikeCount(int id);
    Integer getKiloTalkLikeTotalCount(int id);
}