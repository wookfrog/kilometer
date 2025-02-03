package com.ja.kilometer.lhr.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ja.kilometer.kdy.dto.AttendanceLogDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kdy.dto.UserPointDto;
import com.ja.kilometer.lhr.dto.StaffDto;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;

@Mapper
public interface StaffMapper {
    // 회원 로그인 확인
    UserDto userFindByIdAndPassword(UserDto userDto);
    // 스터디 카페 관리자 로그인 확인
    StudyCafeAdminDto studyCarfeAdminAdminFindByIdAndPassword(StudyCafeAdminDto adminDto);

    // 체크인 
    void registerCheckIn(@Param("userId")int userId, @Param("studyCafeId")int studyCafeId);
    // 체크인 유무 확인
    AttendanceLogDto ischeckIn(int userId);
    // 체크아웃 업데이트
    int exitTimeUpdate(@Param("attendanceId")int attendanceId, @Param("exitTime")double exitTime);
    // 누적 공부시간 업데이트
    void totalTimeUpdate(@Param("userId")int userId, @Param("exitTime")double exitTime);

    // 본사 관리자 로그인 확인
    Map<String,Object> staffFindByIdAndPassword(StaffDto staffDto);
    // 누적 가입자 수
    int getUsersCount();
    // 전체 점포 수
    int getStoresCount();
    // 지점별 점포 수
    List<Map<String,Object>> getStoresByRegio();
    // 닉네임 중복 유무
    int isNickname(String nickname);
    // 레벨 업데이트
    void updateLevel(@Param("userId") int userId, @Param("level")int level);
    // 포인트 추가
    void createPoint(UserPointDto userPointDto);
}