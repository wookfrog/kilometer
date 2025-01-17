package com.ja.kilometer.lhr.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.lhr.mapper.StaffMapper;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;

@Service
public class StaffService {

    @Autowired
    StaffMapper staffMapper;

    public UserDto getUserInfo(UserDto userDto){
        return staffMapper.userFindByIdAndPassword(userDto);
    }

    public StudyCafeAdminDto getStudyUserInfo(StudyCafeAdminDto adminDto){
        return staffMapper.studyCarfeAdminAdminFindByIdAndPassword(adminDto);
    }
}
