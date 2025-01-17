package com.ja.kilometer.lhr.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.psh.dto.StudyCafeAdminDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;

@Mapper
public interface StaffMapper {
    UserDto userFindByIdAndPassword(UserDto userDto);
    StudyCafeAdminDto studyCarfeAdminAdminFindByIdAndPassword(StudyCafeAdminDto adminDto);
}
