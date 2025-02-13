package com.ja.kilometer.kdy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kdy.dto.UserPointDto;
import com.ja.kilometer.kdy.mapper.UserSqlMapper;

@Service
public class UserService {

  @Autowired
  private UserSqlMapper userSqlMapper;

  public UserPointDto getUserPoint(int user_id) {
    return userSqlMapper.findUserPointByUserId(user_id);
  }

  public void registerUserInfo(UserDto userDto){
    userSqlMapper.registerUserInfo(userDto);
  }

}
