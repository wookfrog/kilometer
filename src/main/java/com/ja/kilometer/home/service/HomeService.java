package com.ja.kilometer.home.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.home.mapper.HomeMapper;
import com.ja.kilometer.kdy.dto.UserDto;

@Service
public class HomeService {

    @Autowired
    HomeMapper homeMapper;
    public UserDto getUserInfo(String email){
        return homeMapper.findByEmail(email);
    }
}
