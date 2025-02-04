package com.ja.kilometer.home.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ja.kilometer.jwm.dto.ParentUserDto;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;

@Mapper
public interface HomeMapper {
    UserDto findById(int id);
    UserDto findByEmailUser(String email);
    ParentUserDto findByEmailParent(String email);
    // 결제 내역을 조회하면서 유효한 스터디 카페 정보를 가져오는 쿼리
    List<StudyCafeDto> findValidStudyCafesByUserId(int userId);
}