package com.ja.kilometer.lhr.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.kdy.dto.AttendanceLogDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.lhr.dto.StaffDto;
import com.ja.kilometer.lhr.mapper.StaffMapper;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;

@Service
public class StaffService {

    @Autowired
    StaffMapper staffMapper;

    /**
     * 회원 로그인 확인
     * @param userDto
     * @return UserDto
     */
    public UserDto getUserInfo(UserDto userDto){
        return staffMapper.userFindByIdAndPassword(userDto);
    }

    /**
     * 체크인 등록 
     * @param userId
     * @param studyCafeId
     */
    public void registerCheckIn(int userId, int studyCafeId){
        staffMapper.registerCheckIn(userId, studyCafeId);
    }

    /**
     * 체크인 유무 확인
     * @param userId
     * @return
     */
    public AttendanceLogDto ischeckIn(int userId){
        return staffMapper.ischeckIn(userId);
    }   

    /**
     * 체크아웃 등록 업데이트
     * @param userId
     * @param exitTime
     * @return
     */
    public int exitTimeUpdate(int userId, double exitTime){
        AttendanceLogDto attendanceLogDto = staffMapper.ischeckIn(userId);
        staffMapper.totalTimeUpdate(userId,exitTime);
        return staffMapper.exitTimeUpdate(attendanceLogDto.getId(), exitTime);
    }


    /**
     * 스터디 카페 관리자 로그인 확인
     * @param adminDto
     * @return StudyCafeAdminDto
     */
    public StudyCafeAdminDto getStudyUserInfo(StudyCafeAdminDto adminDto){
        return staffMapper.studyCarfeAdminAdminFindByIdAndPassword(adminDto);
    }


    /**
     * 본사 관리자 로그인 확인
     * @param staffDto
     * @return Map
     */
    public Map<String,Object> getStaffInfo(StaffDto staffDto){
        return staffMapper.staffFindByIdAndPassword(staffDto);
    }

    /**
     * 전체 유저 수
     * @return int
     */
    public int getUsersCount(){
        return staffMapper.getUsersCount();
    }

    /**
     * 전체 점포 수
     * @return int
     */
    public int getStoresCount(){
        return staffMapper.getStoresCount();
    }

    /**
     * 지역별 점포 수 
     * @return Map
     */
    public List<Map<String,Object>> getStoresByRegio(){
        return staffMapper.getStoresByRegio();
    }

    /**
     * 닉네임 중복 확인
     * @param nickname
     * @return boolean
     */
    public boolean isNickname(String nickname){
        return staffMapper.isNickname(nickname) == 0 ? true : false;

    }

    
}
