package com.ja.kilometer.home.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.home.mapper.HomeMapper;
import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;

@Service
public class HomeService {

    @Autowired
    HomeMapper homeMapper;
    
    
    public UserDto getUserInfo(String email){
        return homeMapper.findByEmailUser(email);
    }

    public ParentUserDto getParentUserInfo(String email){
        return homeMapper.findByEmailParent(email);
    }

    public UserDto userInfoFindById(int id){
        return homeMapper.findById(id);
    }

    // 유효한 스터디 카페 결제 정보 가져오기
    public List<StudyCafeDto> findValidStudyCafesByUserId(int userId){
    return homeMapper.findValidStudyCafesByUserId(userId);
    }
}
