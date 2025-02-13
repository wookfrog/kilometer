package com.ja.kilometer.kdy.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kdy.dto.UserPointDto;

@Mapper
public interface UserSqlMapper {

  public UserPointDto findUserPointByUserId(@Param("user_id") int user_id);
  public void registerUserInfo(UserDto userDto);
}
