package com.ja.kilometer.home.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.kdy.dto.UserDto;

@Mapper
public interface HomeMapper {
    UserDto findById(int id);
    UserDto findByEmailUser(String email);
    ParentUserDto findByEmailParent(String email);
}
