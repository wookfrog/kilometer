package com.ja.kilometer.home.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.kdy.dto.UserDto;

@Mapper
public interface HomeMapper {
    UserDto findByEmail(String email);
}
