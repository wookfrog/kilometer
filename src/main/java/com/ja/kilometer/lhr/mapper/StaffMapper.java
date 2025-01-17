package com.ja.kilometer.lhr.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.kdy.dto.UserDto;

@Mapper
public interface StaffMapper {
    UserDto userFindByIdAndPassword(UserDto userDto);
}
